#!/usr/bin/env python3
"""Merge multiple OBJ meshes into a single OBJ with remapped texture-atlas UVs."""

import argparse
import sys
from pathlib import Path


def parse_atlas(atlas_path: Path):
    """Parse atlas description file.

    Format:
        Line 1: N total_width total_height
        Next N lines: filename.obj xleft ytop width height
    """
    with atlas_path.open("r", encoding="utf-8") as f:
        lines = [line.strip() for line in f if line.strip()]

    if not lines:
        raise ValueError("Atlas file is empty.")

    header = lines[0].split()
    if len(header) != 3:
        raise ValueError(f"Invalid header line: {lines[0]!r}")

    count = int(header[0])
    total_w = float(header[1])
    total_h = float(header[2])

    if total_w <= 0 or total_h <= 0:
        raise ValueError("Atlas dimensions must be positive.")

    piece_lines = lines[1:]
    if len(piece_lines) != count:
        raise ValueError(f"Expected {count} piece entries, found {len(piece_lines)}.")

    pieces = []
    for i, line in enumerate(piece_lines, start=2):
        parts = line.rsplit(None, 4)
        if len(parts) != 5:
            raise ValueError(f"Invalid piece entry on line {i}: {line!r}")
        filename, xleft, ytop, width, height = parts
        pieces.append(
            (filename, float(xleft), float(ytop), float(width), float(height))
        )

    return total_w, total_h, pieces


def remap_index(token: str, local_count: int, global_offset: int) -> str:
    """Remap a 1-based positive or negative OBJ index to the merged mesh."""
    if not token:
        return ""
    idx = int(token)
    if idx > 0:
        return str(global_offset + idx)
    if idx < 0:
        return str(global_offset + local_count + 1 + idx)
    raise ValueError("OBJ indices cannot be 0.")


def merge_objs(
    atlas_path: Path,
    output_path: Path,
    object_name: str = "merged",
    top_down_v: bool = False,
) -> None:
    total_w, total_h, pieces = parse_atlas(atlas_path)

    v_offset = 0
    vt_offset = 0
    vn_offset = 0
    smoothing_active = False

    with output_path.open("w", encoding="utf-8") as out:
        out.write(f"o {object_name}\n")

        for filename, xleft, ytop, width, height in pieces:
            obj_path = Path(filename)
            local_v = 0
            local_vt = 0
            local_vn = 0
            warned_uv = False
            piece_set_smoothing = False

            if smoothing_active:
                out.write("s off\n")
                smoothing_active = False

            with obj_path.open("r", encoding="utf-8") as src:
                for raw_line in src:
                    line = raw_line.strip()
                    if not line or line.startswith("#"):
                        continue

                    parts = line.split()
                    cmd = parts[0]

                    if cmd in ("o", "g", "mtllib", "usemtl"):
                        continue

                    if cmd == "v":
                        local_v += 1
                        out.write(line + "\n")

                    elif cmd == "vn":
                        local_vn += 1
                        out.write(line + "\n")

                    elif cmd == "vt":
                        local_vt += 1
                        u = float(parts[1])
                        v = float(parts[2]) if len(parts) > 2 else 0.0

                        if not warned_uv and (u < 0.0 or u > 1.0 or v < 0.0 or v > 1.0):
                            print(
                                f"Warning: {filename} has UV coordinates outside [0..1] "
                                f"(e.g. u={u:g}, v={v:g}); texture wrapping may break after merging.",
                                file=sys.stderr,
                            )
                            warned_uv = True

                        u_new = (xleft + u * width) / total_w
                        if top_down_v:
                            v_new = (ytop + v * height) / total_h
                        else:
                            v_new = ((total_h - ytop - height) + v * height) / total_h

                        extra = (" " + " ".join(parts[3:])) if len(parts) > 3 else ""
                        out.write(f"vt {u_new:.6f} {v_new:.6f}{extra}\n")

                    elif cmd == "f":
                        remapped_verts = []
                        for vert in parts[1:]:
                            comps = vert.split("/")
                            v_idx = remap_index(comps[0], local_v, v_offset)
                            if len(comps) == 1:
                                remapped_verts.append(v_idx)
                            elif len(comps) == 2:
                                vt_idx = remap_index(comps[1], local_vt, vt_offset)
                                remapped_verts.append(f"{v_idx}/{vt_idx}")
                            else:
                                vt_idx = remap_index(comps[1], local_vt, vt_offset)
                                vn_idx = remap_index(comps[2], local_vn, vn_offset)
                                remapped_verts.append(f"{v_idx}/{vt_idx}/{vn_idx}")
                        out.write("f " + " ".join(remapped_verts) + "\n")

                    elif cmd == "l":
                        remapped_verts = []
                        for vert in parts[1:]:
                            comps = vert.split("/")
                            v_idx = remap_index(comps[0], local_v, v_offset)
                            if len(comps) == 1:
                                remapped_verts.append(v_idx)
                            else:
                                vt_idx = remap_index(comps[1], local_vt, vt_offset)
                                remapped_verts.append(f"{v_idx}/{vt_idx}")
                        out.write("l " + " ".join(remapped_verts) + "\n")

                    elif cmd == "p":
                        remapped_verts = [
                            remap_index(tok, local_v, v_offset) for tok in parts[1:]
                        ]
                        out.write("p " + " ".join(remapped_verts) + "\n")

                    elif cmd == "s":
                        piece_set_smoothing = True
                        smoothing_active = len(parts) > 1 and parts[1].lower() not in ("0", "off")
                        out.write(line + "\n")

                    else:
                        out.write(line + "\n")

            if not piece_set_smoothing:
                smoothing_active = False

            v_offset += local_v
            vt_offset += local_vt
            vn_offset += local_vn


def main() -> None:
    parser = argparse.ArgumentParser(
        description="Merge multiple OBJ files into one with remapped atlas UV coordinates."
    )
    parser.add_argument("atlas", type=Path, help="Path to atlas description text file.")
    parser.add_argument("output", type=Path, help="Path to output merged OBJ file.")
    parser.add_argument(
        "--object-name",
        default="merged",
        help="Object name for the merged OBJ (default: merged).",
    )
    parser.add_argument(
        "--top-down-v",
        action="store_true",
        help="Use top-down UV V-axis (v=0 at top) instead of standard OBJ/Blender (v=0 at bottom).",
    )
    args = parser.parse_args()
    merge_objs(args.atlas, args.output, args.object_name, args.top_down_v)


if __name__ == "__main__":
    main()
