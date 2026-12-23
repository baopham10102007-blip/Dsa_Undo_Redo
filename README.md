# Undo / Redo Text Editor

**Đồ án môn Cấu trúc dữ liệu và Giải thuật – Chủ đề 6**  
Trình soạn thảo văn bản dòng lệnh được xây dựng bằng Java, có hỗ trợ Undo/Redo.

## 1. Giới thiệu

Project xây dựng một trình soạn thảo văn bản chạy trên Console. Nội dung văn bản được quản lý theo từng dòng bằng **danh sách liên kết kép**. Các thao tác chỉnh sửa được đóng gói thành đối tượng lệnh (Command) và quản lý bằng hai ngăn xếp để hỗ trợ **Undo** và **Redo**.

Các chức năng chính:

- Thêm, sửa và xóa dòng văn bản.
- Di chuyển con trỏ đến dòng trước, dòng sau hoặc một dòng được chỉ định.
- Tìm những dòng có chứa từ khóa.
- Thay thế lần xuất hiện đầu tiên hoặc thay thế tất cả các lần xuất hiện.
- Mở và lưu tệp văn bản bằng mã hóa UTF-8.
- Hoàn tác và thực hiện lại các thao tác chỉnh sửa.
- Xem thống kê số dòng, số lệnh Undo/Redo và dung lượng lịch sử ước lượng.

## 2. Yêu cầu môi trường

- **JDK 17 trở lên**.
- Terminal/Command Prompt/PowerShell hoặc IntelliJ IDEA.
- Không cần cài đặt thư viện bên ngoài; project sử dụng các thư viện có sẵn trong Java.

Kiểm tra phiên bản Java và trình biên dịch:

```bash
java -version
javac -version
```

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
| `Main.java` | Khởi tạo danh sách văn bản, bộ quản lý lịch sử, DocumentService và giao diện dòng lệnh. |
| `LineNode` | Đại diện cho một dòng, gồm nội dung và liên kết `prev`, `next`. |
| `LineDoublyLinkedList` | Quản lý các dòng bằng danh sách liên kết kép và con trỏ hiện tại. |
| `CustomStack` | Cài đặt ngăn xếp LIFO bằng danh sách liên kết kép. |
| `EditCommand` | Giao diện chung cho các lệnh có thể thực hiện, hoàn tác và ước lượng bộ nhớ. |
| `InsertLineCommand`, `EditLineCommand`, `DeleteLineCommand` | Đóng gói thao tác thêm, sửa và xóa dòng. |
| `BatchReplaceCommand` | Gom nhiều `EditLineCommand` thành một lệnh tổng hợp để Undo/Redo thay thế toàn bộ. |
| `HistoryManager` | Quản lý `undoStack`, `redoStack`, việc gộp lệnh sửa và giới hạn bộ nhớ lịch sử. |
| `DocumentService` | Xử lý tìm kiếm, thay thế, mở tệp, lưu tệp và đường dẫn tệp hiện tại. |
| `CommandLineUI` | Nhận lệnh từ người dùng và hiển thị nội dung văn bản trên Console. |
| `BenchmarkRunner` | Lớp dành cho chức năng đo hiệu năng; trong phiên bản mã nguồn hiện tại lớp này chưa được triển khai. |

## 4. Biên dịch project

Mở Terminal/PowerShell tại thư mục gốc `Dsa_Undo_Redo-master` (thư mục chứa `src`).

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

Nếu biên dịch thành công, các file `.class` sẽ được tạo trong thư mục `out` theo đúng cấu trúc package.

## 5. Chạy chương trình

### Chạy với tài liệu trống

```bash
java -cp out Main
```

### Chạy và mở sẵn tệp dữ liệu mẫu

```bash
java -cp out Main mau_thu_STT3.txt
```

Có thể truyền đường dẫn tới một tệp văn bản khác làm tham số đầu tiên. Nếu không mở được tệp khởi tạo, chương trình sẽ hiển thị cảnh báo và vẫn khởi động giao diện với tài liệu trống.

Sau khi chạy, chương trình hiển thị nội dung văn bản, dòng hiện tại (đánh dấu bằng `>`), số dòng và trạng thái Undo/Redo. Nhập `help` để xem các lệnh được hỗ trợ.

## 6. Các lệnh sử dụng

| Lệnh | Cách dùng | Mô tả |
|---|---|---|
| `help` | `help` | Hiển thị danh sách lệnh. |
| `insert` | `insert Noi dung dong moi` | Chèn một dòng mới ngay sau dòng hiện tại. |
| `edit` | `edit Noi dung moi` | Thay nội dung dòng hiện tại. |
| `delete` / `del` | `delete` | Xóa dòng hiện tại. |
| `up` | `up` | Di chuyển con trỏ lên dòng trước. |
| `down` | `down` | Di chuyển con trỏ xuống dòng sau. |
| `goto` | `goto 3` | Di chuyển con trỏ đến dòng số 3. Số dòng bắt đầu từ 1. |
| `find` | `find Java` | Tìm các dòng chứa từ khóa. Tìm kiếm phân biệt chữ hoa/chữ thường. |
| `replace` | `replace Java Kotlin` | Thay lần xuất hiện đầu tiên của `Java` trong toàn bộ tài liệu bằng `Kotlin`. |
| `replaceall` | `replaceall Java Kotlin` | Thay tất cả lần xuất hiện không chồng lấn của `Java` trong toàn bộ tài liệu bằng `Kotlin`. |
| `undo` | `undo` | Hoàn tác thao tác chỉnh sửa gần nhất. |
| `redo` | `redo` | Thực hiện lại thao tác vừa Undo. |
| `open` | `open mau_thu_STT3.txt` | Mở tệp văn bản. Lịch sử Undo/Redo của tài liệu cũ được xóa sau khi đọc tệp thành công. |
| `save` | `save ketqua.txt` | Lưu tài liệu hiện tại vào tệp. |
| `stats` | `stats` | Hiển thị số dòng, kích thước hai Stack và dung lượng lịch sử ước lượng. |
| `exit` / `quit` | `exit` | Thoát chương trình. |

### Từ khóa hoặc nội dung có khoảng trắng

Lệnh `insert`, `edit`, `find`, `open` và `save` nhận phần nội dung/đường dẫn còn lại sau tên lệnh.

Với `replace` và `replaceall`, có thể đặt từ khóa hoặc chuỗi thay thế có khoảng trắng trong dấu ngoặc kép. Ví dụ:

```text
replace "lap trinh" "phat trien phan mem"
replaceall "Java co ban" "Java nang cao"
```

Với từ khóa một từ, có thể dùng cú pháp thông thường:

```text
replace Java Kotlin
replaceall Java Kotlin
```

## 7. Hướng dẫn kiểm thử bằng dữ liệu mẫu

Project đi kèm file `mau_thu_STT3.txt` gồm **20 dòng**, có dữ liệu tiếng Việt có dấu, từ khóa `Java`, từ khóa `java` viết thường, dòng chứa từ khóa lặp lại và dòng không chứa từ khóa.

Khởi động chương trình với dữ liệu mẫu:

```bash
java -cp out Main mau_thu_STT3.txt
```

Sau đó nhập lần lượt các lệnh sau. Nên mở lại file mẫu trước mỗi nhóm kiểm thử thay thế để kết quả không bị ảnh hưởng bởi thao tác trước đó.

### Kiểm thử 1: Tìm kiếm phân biệt chữ hoa/chữ thường

```text
find Java
```

Kết quả mong đợi:

```text
[RESULT] Tim thay tai cac dong: [2, 3, 4, 5, 9, 10, 11, 12, 14, 15, 17, 18]
```

Tiếp tục:

```text
find java
```

Kết quả mong đợi:

```text
[RESULT] Tim thay tai cac dong: [6]
```

### Kiểm thử 2: Thay lần xuất hiện đầu tiên và Undo/Redo

```text
open mau_thu_STT3.txt
replace Java Kotlin
undo
redo
```

`replace` chỉ thay đúng **một lần xuất hiện đầu tiên** trong toàn bộ tài liệu. `undo` khôi phục nội dung cũ; `redo` áp dụng lại nội dung đã thay.

### Kiểm thử 3: Thay thế toàn bộ bằng một lần Undo

```text
open mau_thu_STT3.txt
replaceall Java Kotlin
undo
redo
```

Kết quả xử lý của `DocumentService.replaceAll()` là **14 lần xuất hiện được thay thế trên 12 dòng bị ảnh hưởng**. Tất cả các dòng được thay thế được gom vào một `BatchReplaceCommand`, vì vậy một lệnh `undo` có thể khôi phục toàn bộ nhóm thay thế.

### Kiểm thử 4: Không tìm thấy từ khóa

```text
open mau_thu_STT3.txt
stats
replaceall KhongCoTuKhoa X
stats
```

Lệnh thay thế trả về `0`; không tạo lệnh batch và không làm tăng số phần tử Undo Stack.

### Kiểm thử 5: Lưu tệp

```text
open mau_thu_STT3.txt
save ketqua_STT3_test.txt
```

Tệp `ketqua_STT3_test.txt` được tạo tại thư mục làm việc hiện tại. Nội dung được ghi bằng UTF-8.

## 8. Một số nguyên tắc hoạt động

- **Danh sách liên kết kép:** mỗi dòng là một `LineNode`, có liên kết đến Node trước và Node sau.
- **Undo/Redo:** sử dụng hai Stack theo nguyên tắc LIFO.
- **Command Pattern:** mỗi thao tác chỉnh sửa được đóng gói thành một lệnh có `execute()`, `undo()` và `estimateMemoryBytes()`.
- **Batch Replace:** `execute()` chạy các lệnh con từ đầu đến cuối; `undo()` chạy từ cuối về đầu.
- **Mở tệp:** nội dung được đọc bằng `Files.readAllLines()` với `StandardCharsets.UTF_8`; sau khi đọc thành công, lịch sử cũ được xóa rồi các dòng mới được đưa vào danh sách liên kết.
- **Lưu tệp:** nội dung các Node được gom vào danh sách rồi ghi bằng `Files.write()` với UTF-8.
- **Giới hạn lịch sử:** `Main.java` thiết lập ngưỡng 512 KB cho dung lượng lịch sử ước lượng. Đây là giá trị ước lượng do project quy định, không phải số đo chính xác heap RAM của JVM.

## 9. Lưu ý về phiên bản mã nguồn hiện tại

1. `BenchmarkRunner.java` hiện mới có khai báo package và lớp rỗng; chức năng đo thời gian/bộ nhớ chưa được triển khai trong ZIP này.
2. Phần hướng dẫn lệnh trên Console hiện có nhắc `viewall`, nhưng `CommandLineUI` chưa có nhánh xử lý lệnh này. Vì vậy, không sử dụng `viewall` trong phiên bản hiện tại.
3. Thông báo Console của `replaceall` hiện ghi số lượng là “dong”, trong khi giá trị mà `DocumentService.replaceAll()` trả về là **số lần xuất hiện được thay thế**. Với dữ liệu mẫu, giá trị là 14 lần trên 12 dòng.
4. File mẫu 20 dòng được cung cấp cùng project là `mau_thu_STT3.txt`. Phiên bản ZIP không kèm bộ dữ liệu 10.000 dòng.

## 10. Thông tin đồ án

- **Tên đề tài:** Trình soạn thảo văn bản dòng lệnh có Undo/Redo.
- **Môn học:** Cấu trúc dữ liệu và Giải thuật.
- **Ngôn ngữ:** Java (JDK 17+).
- **Cấu trúc dữ liệu trọng tâm:** Doubly Linked List và Stack.
- **Mẫu dữ liệu:** `mau_thu_STT3.txt` (20 dòng).
- **Nguồn README:** `chatGPT`
