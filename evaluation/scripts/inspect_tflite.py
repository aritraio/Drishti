#!/usr/bin/env python3
"""Pure-stdlib inspector for MediaPipe / TFLite Object Detector `.tflite` files.

Checks file hashes, FlatBuffer input/output tensor signatures, embedded
TFLITE_METADATA strings (excluding raw anchor tables), and bundled `labels.txt`.
Never reads camera images, personal data, or OCR text.
"""

from __future__ import annotations

import argparse
import hashlib
import re
import struct
import sys
import zipfile
from pathlib import Path

TENSOR_TYPES = {
    0: "FLOAT32",
    1: "FLOAT16",
    2: "INT32",
    3: "UINT8",
    4: "INT64",
    5: "STRING",
    6: "BOOL",
    7: "INT16",
    8: "COMPLEX64",
    9: "INT8",
}

DESK_CANDIDATES = {
    "bottle": "primary",
    "cup": "primary",
    "book": "primary",
    "laptop": "primary",
    "bowl": "backup",
    "keyboard": "backup",
    "mouse": "backup",
    "remote": "backup",
}

EXPLICIT_EXCLUSIONS = {"chair", "cell phone"}
ABSENT_NON_COCO = {"key", "keys", "wallet", "glasses", "eyeglasses", "pen", "pencil"}


def _u8(b: bytes, o: int) -> int:
    return b[o]


def _u16(b: bytes, o: int) -> int:
    return struct.unpack_from("<H", b, o)[0]


def _u32(b: bytes, o: int) -> int:
    return struct.unpack_from("<I", b, o)[0]


def _i32(b: bytes, o: int) -> int:
    return struct.unpack_from("<i", b, o)[0]


def _f32(b: bytes, o: int) -> float:
    return struct.unpack_from("<f", b, o)[0]


def _field_pos(b: bytes, tbl: int, idx: int) -> int | None:
    vt = tbl - _i32(b, tbl)
    vt_len = _u16(b, vt)
    off = 4 + idx * 2
    if off >= vt_len:
        return None
    f = _u16(b, vt + off)
    return None if f == 0 else tbl + f


def _read_str(b: bytes, pos: int) -> str:
    s = pos + _u32(b, pos)
    n = _u32(b, s)
    return b[s + 4 : s + 4 + n].decode("utf-8", errors="replace")


def _read_vec(b: bytes, pos: int) -> tuple[int, int]:
    v = pos + _u32(b, pos)
    n = _u32(b, v)
    return v + 4, n


def _dump_tensor(data: bytes, tv: int, tidx: int) -> str:
    tp = tv + tidx * 4
    t = tp + _u32(data, tp)
    shape: list[int] = []
    ps = _field_pos(data, t, 0)
    if ps is not None:
        av, an = _read_vec(data, ps)
        shape = [_i32(data, av + k * 4) for k in range(an)]
    pt = _field_pos(data, t, 1)
    ttype = TENSOR_TYPES.get(_u8(data, pt), str(_u8(data, pt))) if pt is not None else "FLOAT32"
    pn = _field_pos(data, t, 3)
    name = _read_str(data, pn) if pn is not None else ""
    qinfo = ""
    pq = _field_pos(data, t, 4)
    if pq is not None:
        qt = pq + _u32(data, pq)
        psc = _field_pos(data, qt, 2)
        pzp = _field_pos(data, qt, 3)
        parts: list[str] = []
        if psc is not None:
            scv, scn = _read_vec(data, psc)
            parts.append(f"scale={[_f32(data, scv + k * 4) for k in range(min(scn, 4))]}")
        if pzp is not None:
            zpv, zpn = _read_vec(data, pzp)
            parts.append(
                f"zero_point={[struct.unpack_from('<q', data, zpv + k * 8)[0] for k in range(min(zpn, 4))]}"
            )
        if parts:
            qinfo = " " + " ".join(parts)
    return f"idx={tidx} name={name!r} type={ttype} shape={shape}{qinfo}"


def _parse_tflite_metadata_strings(meta_bytes: bytes) -> dict[str, object]:
    """Parse key ModelMetadata fields (schema M001) without printing raw anchor blobs."""
    if len(meta_bytes) < 8 or meta_bytes[4:8] != b"M001":
        return {"raw_header": meta_bytes[:16].hex()}
    root = _u32(meta_bytes, 0)
    # ModelMetadata: 0=name, 1=description, 2=version, 3=subgraph_metadata, 4=author, 5=license, 6=associated_files, 7=min_parser_version
    info: dict[str, object] = {}
    for idx, field in ((0, "name"), (1, "description"), (2, "version"), (4, "author"), (5, "license"), (7, "min_parser_version")):
        pos = _field_pos(meta_bytes, root, idx)
        if pos is not None:
            info[field] = _read_str(meta_bytes, pos)
    p_assoc = _field_pos(meta_bytes, root, 6)
    if p_assoc is not None:
        av, an = _read_vec(meta_bytes, p_assoc)
        files = []
        for k in range(an):
            fp = av + k * 4
            fobj = fp + _u32(meta_bytes, fp)
            pn = _field_pos(meta_bytes, fobj, 0)
            pd = _field_pos(meta_bytes, fobj, 1)
            files.append(
                {
                    "name": _read_str(meta_bytes, pn) if pn is not None else "",
                    "description": _read_str(meta_bytes, pd) if pd is not None else "",
                }
            )
        info["associated_files"] = files
    # Extract normalization mean/std if present in SubGraphMetadata[0].input_tensor_metadata[0]
    p_sg = _field_pos(meta_bytes, root, 3)
    if p_sg is not None:
        sv, sn = _read_vec(meta_bytes, p_sg)
        if sn > 0:
            sg0 = sv + _u32(meta_bytes, sv)
            p_in = _field_pos(meta_bytes, sg0, 2)
            if p_in is not None:
                iv, in_ = _read_vec(meta_bytes, p_in)
                if in_ > 0:
                    tm0 = iv + _u32(meta_bytes, iv)
                    p_tname = _field_pos(meta_bytes, tm0, 0)
                    p_tdesc = _field_pos(meta_bytes, tm0, 1)
                    tinfo: dict[str, object] = {}
                    if p_tname is not None:
                        tinfo["name"] = _read_str(meta_bytes, p_tname)
                    if p_tdesc is not None:
                        tinfo["description"] = _read_str(meta_bytes, p_tdesc)
                    info["input_tensor_metadata_0"] = tinfo
            # Check output metadata names
            p_out = _field_pos(meta_bytes, sg0, 3)
            if p_out is not None:
                ov, on = _read_vec(meta_bytes, p_out)
                out_names = []
                for k in range(on):
                    op = ov + k * 4
                    otm = op + _u32(meta_bytes, op)
                    pn = _field_pos(meta_bytes, otm, 0)
                    out_names.append(_read_str(meta_bytes, pn) if pn is not None else "")
                info["output_tensor_metadata_names"] = out_names
    return info


def inspect_file(path: Path) -> None:
    data = path.read_bytes()
    print(f"\n=== {path.name} ===")
    print(f"bytes: {len(data)}")
    print(f"md5: {hashlib.md5(data).hexdigest()}")
    print(f"sha256: {hashlib.sha256(data).hexdigest()}")
    print(f"magic@4: {data[4:8]!r}")
    if data[4:8] != b"TFL3":
        print("ERROR: unexpected FlatBuffer magic", file=sys.stderr)
        return

    root = _u32(data, 0)
    p_desc = _field_pos(data, root, 3)
    if p_desc is not None:
        print(f"model_description: {_read_str(data, p_desc)!r}")

    p_sub = _field_pos(data, root, 2)
    if p_sub is not None:
        sv, sn = _read_vec(data, p_sub)
        sg = sv + _u32(data, sv)
        tv, _ = _read_vec(data, _field_pos(data, sg, 0))  # type: ignore[arg-type]
        p_in = _field_pos(data, sg, 1)
        p_out = _field_pos(data, sg, 2)
        if p_in is not None:
            iv, in_ = _read_vec(data, p_in)
            print("inputs:")
            for k in range(in_):
                print("  " + _dump_tensor(data, tv, _i32(data, iv + k * 4)))
        if p_out is not None:
            ov, on = _read_vec(data, p_out)
            print("outputs:")
            for k in range(on):
                print("  " + _dump_tensor(data, tv, _i32(data, ov + k * 4)))

    p_meta = _field_pos(data, root, 6)
    p_bufs = _field_pos(data, root, 4)
    if p_meta is not None and p_bufs is not None:
        mv, mn = _read_vec(data, p_meta)
        bv, _ = _read_vec(data, p_bufs)
        print("metadata_entries:")
        for k in range(mn):
            mp = mv + k * 4
            m = mp + _u32(data, mp)
            mname = _read_str(data, _field_pos(data, m, 0))  # type: ignore[arg-type]
            bidx = _u32(data, _field_pos(data, m, 1))  # type: ignore[arg-type]
            bp = bv + bidx * 4
            bobj = bp + _u32(data, bp)
            p_data = _field_pos(data, bobj, 0)
            if p_data is None:
                continue
            dv, dn = _read_vec(data, p_data)
            raw = data[dv : dv + dn]
            if mname == "TFLITE_METADATA":
                parsed = _parse_tflite_metadata_strings(raw)
                print(f"  {mname} ({dn} B):")
                for key, val in parsed.items():
                    print(f"    {key}: {val!r}")
            else:
                strs = [s.decode("ascii", errors="ignore") for s in re.findall(rb"[ -~]{4,}", raw)]
                print(f"  {mname} ({dn} B): {strs}")

    if zipfile.is_zipfile(path):
        with zipfile.ZipFile(path) as z:
            print(f"zip_entries: {z.namelist()}")
            for entry in z.namelist():
                if not entry.endswith(".txt"):
                    continue
                lines = z.read(entry).decode("utf-8").splitlines()
                non_placeholder = [(i, l.strip()) for i, l in enumerate(lines) if l.strip() != "???"]
                print(f"  {entry}: {len(lines)} slots, {len(non_placeholder)} named COCO labels")
                label_to_idx = {lbl: idx for idx, lbl in non_placeholder}
                print("  desk_candidates:")
                for lbl, tier in DESK_CANDIDATES.items():
                    print(f"    {lbl:10s} tier={tier:7s} index={label_to_idx.get(lbl, 'MISSING')}")
                print("  explicit_exclusions:")
                for lbl in sorted(EXPLICIT_EXCLUSIONS):
                    print(f"    {lbl:10s} index={label_to_idx.get(lbl, 'ABSENT')} (MUST NOT EXPOSE)")
                print("  non_coco_absent_check:")
                hits = sorted(lbl for lbl in ABSENT_NON_COCO if lbl in label_to_idx)
                print(f"    present_in_labelmap={hits}")
    else:
        print("zip_entries: none")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("models", nargs="+", type=Path, help="Path(s) to .tflite files")
    args = parser.parse_args()
    for p in args.models:
        if not p.is_file():
            print(f"ERROR: file not found: {p}", file=sys.stderr)
            return 2
        inspect_file(p)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
