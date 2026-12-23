# Undo / Redo Text Editor

- **Tên nhóm:** `Nhóm 3`
- **Tên đề tài:** Trình soạn thảo văn bản dòng lệnh có chức năng Undo / Redo (Undo / Redo Text Editor).
- **Môn học:** Cấu trúc dữ liệu và Giải thuật (CTDL-GT).
- **Ngôn ngữ lập trình:** Java (JDK 17 trở lên).

Danh sách thành viên

| STT | MSSV | Họ và tên |
|---:|---|---|
| 1 | 25162008 | Phạm Gia Bảo |
| 2 | 25162064 | Hoàng Lê Anh Khoa |
| 3 | 25162071 | Nguyễn Thanh Liêm |
| 4 | 25162057 | Nguyễn Thế Khang |

## 1. Giới thiệu

Project xây dựng một trình soạn thảo văn bản chạy trên cửa sổ dòng lệnh (Console). Văn bản được lưu theo từng dòng bằng **danh sách liên kết kép**. Các thao tác chỉnh sửa được đóng gói thành đối tượng lệnh (Command) và được quản lý bằng hai ngăn xếp để hỗ trợ **Undo** (hoàn tác) và **Redo** (làm lại).

Các chức năng hiện có:

- Thêm, sửa và xóa dòng văn bản.
- Di chuyển con trỏ lên, xuống hoặc đến một dòng được chỉ định.
- Tìm các dòng có chứa từ khóa.
- Thay thế lần xuất hiện đầu tiên hoặc thay thế tất cả các lần xuất hiện của từ khóa trong tài liệu.
- Mở và lưu tệp văn bản bằng mã hóa UTF-8.
- Hoàn tác và thực hiện lại các thao tác chỉnh sửa.
- Xem số dòng, số lệnh trong Undo/Redo Stack và dung lượng lịch sử được ước lượng.

## 2. Yêu cầu môi trường

- **JDK 17 trở lên** (cần cả `java` và `javac`).
- Windows PowerShell/Command Prompt hoặc Terminal trên macOS/Linux.
- Không cần cài thêm thư viện bên ngoài; project chỉ sử dụng các thư viện có sẵn trong Java.

Kiểm tra môi trường:

```bash
java -version
javac -version
```

Nếu hai lệnh trên hiển thị phiên bản JDK phù hợp, có thể tiến hành biên dịch project.

## 3. Cấu trúc thư mục

```text
Dsa_Undo_Redo-master/
├── README.md
├── mau_thu_STT3.txt
└── src/
    ├── Main.java
    ├── cli/
    │   └── CommandLineUI.java
    ├── command/
    │   ├── BatchReplaceCommand.java
    │   ├── DeleteLineCommand.java
    │   ├── EditCommand.java
    │   ├── EditLineCommand.java
    │   ├── HistoryManager.java
    │   └── InsertLineCommand.java
    ├── datastructure/
    │   ├── CustomStack.java
    │   ├── LineDoublyLinkedList.java
    │   └── LineNode.java
    ├── service/
    │   └── DocumentService.java
    └── util/
        └── BenchmarkRunner.java
```

### Vai trò các thành phần

| Thành phần | Chức năng |
|---|---|
| `Main.java` | Điểm bắt đầu chương trình; khởi tạo danh sách văn bản, `HistoryManager`, `DocumentService` và giao diện dòng lệnh. Có thể mở sẵn một tệp nếu truyền đường dẫn khi chạy. |
| `LineNode` | Đại diện cho một dòng văn bản, lưu nội dung cùng hai liên kết `prev` và `next`. |
| `LineDoublyLinkedList` | Quản lý các dòng bằng danh sách liên kết kép và con trỏ dòng hiện tại (`cursor`). |
| `CustomStack` | Cài đặt ngăn xếp tổng quát theo nguyên tắc LIFO bằng danh sách liên kết kép. |
| `EditCommand` | Interface chung cho các lệnh có thể thực hiện, hoàn tác và ước lượng bộ nhớ. |
| `InsertLineCommand` | Đóng gói thao tác thêm dòng. |
| `EditLineCommand` | Đóng gói thao tác sửa nội dung một dòng, lưu nội dung cũ và nội dung mới. |
| `DeleteLineCommand` | Đóng gói thao tác xóa dòng. |
| `BatchReplaceCommand` | Gom nhiều `EditLineCommand` thành một lệnh tổng hợp để Undo/Redo toàn bộ thao tác thay thế. `execute()` duyệt xuôi, `undo()` duyệt ngược. |
| `HistoryManager` | Quản lý `undoStack`, `redoStack`, việc gộp lệnh sửa và giới hạn bộ nhớ lịch sử. |
| `DocumentService` | Xử lý tìm kiếm, thay thế, mở tệp, lưu tệp và thông tin đường dẫn tệp hiện tại. |
| `CommandLineUI` | Nhận lệnh, gọi các chức năng tương ứng và hiển thị nội dung văn bản trên Console. |
| `BenchmarkRunner` | Khung lớp dành cho đo hiệu năng; trong phiên bản ZIP này chưa có phần triển khai đo thời gian hoặc bộ nhớ. |

## 4. Biên dịch project

Mở PowerShell/Terminal tại thư mục gốc `Dsa_Undo_Redo-master` – tức thư mục chứa `src` và `README.md`.

### Windows PowerShell

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$sources = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $sources
```

### macOS / Linux (Bash)

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
```

Nếu biên dịch thành công, các file `.class` được tạo trong thư mục `out`. Thư mục này không cần có sẵn trong file ZIP vì có thể tạo lại bằng lệnh biên dịch.

## 5. Chạy chương trình

### 5.1. Chạy với tài liệu trống

```bash
java -cp out Main
```

### 5.2. Khởi động và mở sẵn dữ liệu mẫu

```bash
java -cp out Main mau_thu_STT3.txt
```

Có thể thay `mau_thu_STT3.txt` bằng đường dẫn đến một tệp văn bản khác. Đường dẫn tương đối được tính từ thư mục làm việc hiện tại. Nếu không mở được tệp truyền vào lúc khởi động, chương trình hiển thị cảnh báo và vẫn chạy với tài liệu trống.

Sau khi khởi động, chương trình hiển thị tên tệp, nội dung các dòng, dấu `>` tại dòng đang được chọn và trạng thái Cursor/Undo/Redo. Nhập `help` để xem danh sách lệnh được giao diện hiển thị.

## 6. Các lệnh sử dụng

| Lệnh | Cách dùng | Mô tả |
|---|---|---|
| `help` | `help` | Hiển thị hướng dẫn lệnh. |
| `insert` | `insert Noi dung dong moi` | Chèn một dòng mới ngay sau dòng hiện tại. |
| `edit` | `edit Noi dung moi` | Thay nội dung dòng hiện tại. |
| `delete` / `del` | `delete` | Xóa dòng hiện tại. |
| `up` | `up` | Di chuyển con trỏ lên dòng trước. |
| `down` | `down` | Di chuyển con trỏ xuống dòng sau. |
| `goto` | `goto 3` | Di chuyển con trỏ đến dòng số 3; số dòng bắt đầu từ 1. |
| `find` | `find Java` | Tìm các dòng có chứa từ khóa; phân biệt chữ hoa và chữ thường. Phần sau tên lệnh được dùng làm từ khóa, có thể chứa khoảng trắng. |
| `replace` | `replace Java Kotlin` | Thay lần xuất hiện đầu tiên của `Java` trong toàn bộ tài liệu bằng `Kotlin`. |
| `replaceall` | `replaceall Java Kotlin` | Thay tất cả lần xuất hiện không chồng lấn của `Java` trong toàn bộ tài liệu bằng `Kotlin`. Các dòng bị ảnh hưởng được gom thành một lệnh Undo. |
| `undo` | `undo` | Hoàn tác thao tác chỉnh sửa gần nhất. |
| `redo` | `redo` | Thực hiện lại thao tác vừa Undo. |
| `open` | `open mau_thu_STT3.txt` | Mở tệp văn bản. Sau khi đọc tệp thành công, lịch sử Undo/Redo của tài liệu trước được xóa. |
| `save` | `save ketqua.txt` | Lưu tài liệu hiện tại vào tệp được chỉ định. |
| `stats` | `stats` | Hiển thị số dòng, số lệnh Undo/Redo và dung lượng lịch sử ước lượng. |
| `exit` / `quit` | `exit` | Thoát chương trình. |

### Nội dung hoặc từ khóa có khoảng trắng

Các lệnh `insert`, `edit`, `find`, `open` và `save` lấy phần còn lại sau tên lệnh làm nội dung, từ khóa hoặc đường dẫn. Ví dụ:

```text
insert Hom nay toi hoc cau truc du lieu
find ngon ngu lap trinh
```

Với `replace` và `replaceall`, có thể đặt từ khóa hoặc chuỗi thay thế nhiều từ trong dấu ngoặc kép:

```text
replace "lap trinh" "phat trien phan mem"
replaceall "Java co ban" "Java nang cao"
```

Với từ khóa một từ, có thể dùng cú pháp ngắn:

```text
replace Java Kotlin
replaceall Java Kotlin
```

Lưu ý: phiên bản hiện tại không tự bỏ dấu ngoặc kép quanh đường dẫn trong lệnh `open` hoặc `save`; nên dùng đường dẫn không có khoảng trắng để tránh lỗi phân tích đường dẫn.

## 7. Kiểm thử bằng dữ liệu mẫu

File `mau_thu_STT3.txt` đi kèm project có **20 dòng**, bao gồm:

- Từ khóa `Java` viết hoa ở nhiều vị trí.
- Từ khóa `java` viết thường để kiểm tra phân biệt hoa/thường.
- Các dòng có hai lần xuất hiện từ khóa.
- Các dòng không chứa từ khóa.
- Nội dung tiếng Việt có dấu để kiểm tra đọc/ghi UTF-8.

Khởi động với dữ liệu mẫu:

```bash
java -cp out Main mau_thu_STT3.txt
```

### Kiểm thử 1: Tìm kiếm và phân biệt chữ hoa/chữ thường

Nhập:

```text
find Java
find java
```

Kết quả mong đợi:

```text
[RESULT] Tim thay tai cac dong: [2, 3, 4, 5, 9, 10, 11, 12, 14, 15, 17, 18]
[RESULT] Tim thay tai cac dong: [6]
```

Điều này cho thấy `findLines()` sử dụng phép tìm kiếm phân biệt chữ hoa và chữ thường.

### Kiểm thử 2: Thay lần đầu tiên và Undo/Redo

Nhập:

```text
replace Java Kotlin
undo
redo
```

`replace` chỉ thay một lần xuất hiện đầu tiên trong toàn bộ tài liệu. `undo` khôi phục nội dung cũ; `redo` áp dụng lại nội dung đã thay. Có thể dùng `stats` để quan sát số lệnh trong hai Stack sau mỗi thao tác.

### Kiểm thử 3: Thay thế toàn bộ bằng một lần Undo

Nên mở lại dữ liệu gốc trước khi chạy:

```text
open mau_thu_STT3.txt
replaceall Java Kotlin
undo
redo
```

Kết quả xử lý của `DocumentService.replaceAll()` là **14 lần xuất hiện được thay thế trên 12 dòng bị ảnh hưởng**. Các lệnh sửa từng dòng được gom vào một `BatchReplaceCommand`, vì vậy chỉ cần một lần `undo` để hoàn tác toàn bộ nhóm thay thế.

### Kiểm thử 4: Không tìm thấy từ khóa

```text
open mau_thu_STT3.txt
stats
replaceall KhongCoTuKhoa X
stats
```

Lệnh thay thế trả về `0`. Không tạo `BatchReplaceCommand` và số phần tử Undo Stack không tăng.

### Kiểm thử 5: Lưu tệp

```text
open mau_thu_STT3.txt
save ketqua_STT3_test.txt
```

Tệp `ketqua_STT3_test.txt` được tạo tại thư mục làm việc hiện tại. Nội dung được ghi bằng UTF-8; nếu tệp đã tồn tại, nội dung thông thường của tệp sẽ được ghi đè.

## 8. Nguyên tắc hoạt động chính

- **Danh sách liên kết kép:** mỗi dòng văn bản là một `LineNode`, có liên kết đến Node trước (`prev`) và Node sau (`next`).
- **Stack:** `CustomStack` hoạt động theo nguyên tắc LIFO. `HistoryManager` sử dụng hai Stack riêng cho Undo và Redo.
- **Command Pattern:** mỗi thao tác chỉnh sửa được đóng gói thành một đối tượng lệnh, có các phương thức `execute()`, `undo()` và `estimateMemoryBytes()`.
- **Batch Replace:** `BatchReplaceCommand.execute()` chạy các lệnh con từ đầu đến cuối; `undo()` chạy từ cuối về đầu để hoàn tác theo thứ tự ngược lại.
- **Mở tệp:** `DocumentService.openFile()` đọc toàn bộ tệp bằng `Files.readAllLines()` với `StandardCharsets.UTF_8`. Chỉ sau khi đọc thành công, chương trình mới xóa lịch sử cũ và thay nội dung tài liệu.
- **Lưu tệp:** `DocumentService.saveFile()` duyệt danh sách liên kết, gom nội dung các dòng vào `ArrayList`, sau đó ghi bằng `Files.write()` với UTF-8.
- **Giới hạn lịch sử:** `Main.java` đặt mức giới hạn mặc định là `512 * 1024` byte (512 KB) theo cơ chế ước lượng của project. Đây không phải số đo chính xác heap RAM mà JVM đang sử dụng.

## 9. Giới hạn đã biết của phiên bản này

1. `src/util/BenchmarkRunner.java` hiện chỉ có khai báo package và lớp rỗng; chức năng đo thời gian chạy và bộ nhớ chưa được triển khai trong ZIP này.
2. Phần hướng dẫn lệnh ban đầu của `CommandLineUI` có nhắc `viewall`, nhưng `handleCommand()` chưa có nhánh xử lý lệnh này. Giao diện hiện tại đã hiển thị toàn bộ các dòng trong màn hình mặc định; không cần dùng `viewall`.
3. Thông báo Console của lệnh `replaceall` hiện ghi số lượng là “dong”, trong khi `DocumentService.replaceAll()` trả về **số lần xuất hiện được thay thế**. Với dữ liệu mẫu, giá trị trả về là 14 lần trên 12 dòng.
4. ZIP hiện tại đi kèm bộ dữ liệu mẫu 20 dòng `mau_thu_STT3.txt`; không có tệp mẫu 10.000 dòng.
5. `openFile()` sử dụng `Files.readAllLines()`, tức nạp toàn bộ nội dung tệp vào bộ nhớ trước khi đưa từng dòng vào danh sách liên kết. Với tệp rất lớn, có thể cân nhắc xử lý theo luồng bằng `BufferedReader`.

## 10. Thông tin đồ án

- **Tên đề tài:** Trình soạn thảo văn bản dòng lệnh có Undo / Redo.
- **Môn học:** Cấu trúc dữ liệu và Giải thuật.
- **Ngôn ngữ:** Java (JDK 17 trở lên).
- **Cấu trúc dữ liệu trọng tâm:** Doubly Linked List và Stack.
- **Mẫu dữ liệu:** `mau_thu_STT3.txt` (20 dòng).
- **Nguồn README:** `chatGPT`
