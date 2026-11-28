"""
Xử lý view/assets/house_new.png -> view/assets/house_tile.png
 1. Xóa watermark ngôi sao ở móng đá góc dưới phải bằng cách clone pixel đá sạch
    từ khối móng bên cạnh (cùng hàng y => giữ nguyên vát sáng / bóng tối / vữa).
 2. Flood-fill từ 4 góc để xóa nền trắng bên ngoài (alpha = 0), không chạm pixel sáng bên trong.
 3. Auto-crop lề trong suốt, resize NEAREST về đúng kích thước house_tile.png cũ.
 4. Backup file cũ -> house_tile_backup.png rồi ghi đè.
"""
import os
import shutil
from collections import deque
from PIL import Image

ROOT = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(ROOT, "view", "assets", "house_new.png")
DST = os.path.join(ROOT, "view", "assets", "house_tile.png")
BACKUP = os.path.join(ROOT, "view", "assets", "house_tile_backup.png")

STAR_CX, STAR_CY, STAR_R = 905, 905, 29


def in_star_mask(x, y):
    dx, dy = abs(x - STAR_CX), abs(y - STAR_CY)
    if dx > STAR_R or dy > STAR_R:
        return False
    if y >= 920 and x <= 895:   # giữ ngọn cỏ xanh
        return False
    if x >= 938:                # giữ viền tối bên phải
        return False
    return dx ** 0.78 + dy ** 0.78 <= 29.5 ** 0.78


def clone_source(x, y):
    if y <= 887:                       # đáy viên đá hàng trên + khe rêu dọc
        return (x, y - 14) if 899 <= x <= 910 else (x - 42, y)
    if y <= 895:                       # đường vữa tối nằm ngang
        return (x - 195, y)
    if x >= 916 and y <= 911:          # vết nứt đá bên phải
        return (x, y + 12)
    return (x - 195, y)                # mặt đá xám


def remove_watermark(im):
    src = im.copy()
    sp, dp = src.load(), im.load()
    for y in range(874, 936):
        for x in range(875, 939):
            if in_star_mask(x, y):
                dp[x, y] = sp[clone_source(x, y)]
    return im


def is_bg(p, min_v, spread):
    r, g, b = p[:3]
    return r >= min_v and g >= min_v and b >= min_v and max(r, g, b) - min(r, g, b) <= spread


def flood_remove_white(im):
    w, h = im.size
    px = im.load()
    seen = bytearray(w * h)
    q = deque()
    for x, y in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
        seen[y * w + x] = 1
        q.append((x, y))
    while q:
        x, y = q.popleft()
        px[x, y] = (0, 0, 0, 0)
        for nx, ny in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)):
            if 0 <= nx < w and 0 <= ny < h and not seen[ny * w + nx] and is_bg(px[nx, ny], 200, 24):
                seen[ny * w + nx] = 1
                q.append((nx, ny))
    # Dọn viền halo JPEG sáng chỉ khi chạm vùng trong suốt
    for _ in range(2):
        fringe = []
        for y in range(h):
            for x in range(w):
                p = px[x, y]
                if p[3] == 0 or not is_bg(p, 150, 24):
                    continue
                for nx, ny in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)):
                    if not (0 <= nx < w and 0 <= ny < h) or px[nx, ny][3] == 0:
                        fringe.append((x, y))
                        break
        for x, y in fringe:
            px[x, y] = (0, 0, 0, 0)
    return im


def main(dst=DST):
    """Dùng: python process_house_tile.py [đường_dẫn_file_đích ...]  (mặc định house_tile.png)"""
    backup = os.path.splitext(dst)[0] + "_backup.png"
    old_w, old_h = Image.open(dst).size
    print(f"{os.path.basename(dst)} cũ: {old_w}x{old_h}")

    im = Image.open(SRC).convert("RGBA")
    im = remove_watermark(im)
    im = flood_remove_white(im)
    bbox = im.getbbox()
    cropped = im.crop(bbox)
    print(f"Auto-crop bbox={bbox} -> {cropped.size[0]}x{cropped.size[1]}")
    out = cropped.resize((old_w, old_h), Image.Resampling.NEAREST)

    if not os.path.exists(backup):
        shutil.copy2(dst, backup)
    out.save(dst)
    print(f"Đã lưu {dst}: {Image.open(dst).size}")


if __name__ == "__main__":
    import sys
    targets = sys.argv[1:] or [DST]
    for t in targets:
        main(os.path.join(ROOT, t) if not os.path.isabs(t) else t)
