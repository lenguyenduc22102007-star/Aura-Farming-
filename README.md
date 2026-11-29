# Aura Farming

Game mô phỏng nông trại bằng Java và JavaFX cho đồ án Lập trình hướng đối tượng. Người chơi cuốc đất, gieo hạt, chăm cây và vật nuôi, thu hoạch và mua bán qua nhiều ngày.

## Chạy trên Windows

Mở thư mục chứa `Main.java` trong VS Code. Bộ đã kiểm tra là **JDK 26 x64** và **JavaFX 27** đi kèm tại `lib/javafx`. Trong PowerShell, đặt `JAVA_HOME` thành thư mục JDK trên máy rồi chạy:

```powershell
$env:JAVA_HOME = 'D:\JDK - Java Development Kit'
.\run.bat
```

Script dùng cả `java` và `javac` của JDK này. Nó biên dịch vào `out/local`, sao chép tài nguyên giao diện rồi mở game. Thư mục này có thể tạo lại từ mã nguồn.

## Kiểm thử

```powershell
.\run_tests.bat
```

Lệnh trên build game rồi chạy các test logic và test lưu/tải JavaFX. Test lưu/tải cần phiên Windows có giao diện và sử dụng thư mục tạm riêng. Khi biên dịch hoặc một test thất bại, script trả mã lỗi khác 0. `GameTest` là màn hình chạy thử tương tác và được tách khỏi bộ test tự động.

Game lưu tiến trình tại `%USERPROFILE%\OnePieceFarm\save.json`. Dữ liệu bên trong dùng định dạng Java Properties.

## Luồng sử dụng công cụ

```mermaid
classDiagram
    PlayerController --> ToolStrategy : chọn công cụ
    ToolStrategy <|.. Hoe
    ToolStrategy <|.. WateringCan
    ToolStrategy ..> Cell : executeOnTarget
    Cell --> "0..1" Crop : cây đang trồng
    Crop <|-- WaterRice
```

Khi người chơi dùng công cụ lên ô đất, `PlayerController` gọi `executeOnTarget(cell)` trên công cụ đang cầm. Mỗi công cụ thực hiện hành vi riêng. Khi chuyển ngày, ô đất cập nhật cây đang trồng theo thời tiết.
