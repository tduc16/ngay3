Note nghiên cứu – Ngày 5
 Đề tài C: Phân trang và truy vấn dữ liệu với Pageable
 Bước 1. Câu hỏi nghiên cứu
Câu hỏi chính:
Vì sao nên phân trang ở tầng Database và `Pageable` trong Spring Data JPA hoạt động như thế nào?
Điều kiểm tra:
Nếu gọi `findAll()` để lấy toàn bộ sách rồi dùng `subList()` chia trang trong Java thì ứng dụng sẽ phải nhận tất cả bản ghi trước khi cắt danh sách. Khi dữ liệu lớn, cách này có thể tốn bộ nhớ và thời gian xử lý.
Mình muốn kiểm tra xem khi truyền `Pageable` vào Repository, Spring Data JPA có chuyển yêu cầu phân trang xuống câu SQL để Database chỉ trả về phần dữ liệu cần lấy hay không..
Mình dùng tài liệu Spring để xem cách truyền `Pageable` vào Repository và phân biệt kết quả trả về là `Page`, `Slice` hay `List`.
Bước 3. Thử nghiệm trong project
File demo:
`src/test/java/com/ngay3/Ngay3/demo/PaginationDemoTest.java`
Môi trường chạy:
- Spring Boot 4.2.0
- Hibernate ORM 7.4.15.Final
- H2 in-memory database: `jdbc:h2:mem:testdb`
Lệnh chạy lại test:
```powershell
.\mvnw.cmd test "-Dtest=PaginationDemoTest"
```
Trong demo, mình tạo 10 bản ghi `Book` và kiểm tra ba trường hợp:
1. `demoDatabasePaginationWithPageable`: gọi `bookRepository.findAll(PageRequest.of(1, 3, Sort.by("price").ascending()))`.
2. `demoInMemoryPaginationLoadsAllRows`: gọi `bookRepository.findAll(Sort.by("price").ascending())`, sau đó dùng `subList(3, 6)` để lấy một phần danh sách.
3. `demoOutOfRangePageReturnsEmptyContentSafely`: yêu cầu `PageRequest.of(99, 3)` để kiểm tra trường hợp số trang vượt quá dữ liệu hiện có.
Bước 4. Kết quả và ghi chép
4.1. Trước khi tìm hiểu
Ban đầu mình chưa rõ `Pageable` xử lý phân trang ở đâu. Mình nghĩ nó có thể chỉ là đối tượng chứa thông tin để cắt danh sách sau khi query xong.
Mình cũng chưa phân biệt rõ `Page`, `Slice` và `List` khi dùng với `Pageable`. Một điểm dễ nhầm nữa là số trang đầu tiên trong Spring Data bắt đầu từ 0, không phải 1.
4.2. Kết quả thử nghiệm
Trường hợp 1: Dùng `Pageable` và trả về `Page<Book>`**
Mình gọi:
```java
bookRepository.findAll(
    PageRequest.of(1, 3, Sort.by("price").ascending())
);
```
Trong lần chạy demo này, Hibernate thực thi 2 câu SQL. Mình kiểm tra số câu lệnh bằng `Statistics.getPrepareStatementCount()` và nhận được kết quả bằng 2.

Câu SQL lấy dữ liệu của trang:
```sql
select b1_0.id, b1_0.author, b1_0.price, b1_0.title
from books b1_0
order by b1_0.price
offset ? rows fetch first ? rows only
```
Câu SQL đếm tổng số bản ghi:
```sql
select count(b1_0.id) from books b1_0
```
Với `PageRequest.of(1, 3, ...)`, kết quả là trang thứ hai vì `page` bắt đầu từ 0. Ba giá trị price nhận được trong demo là `40.0`, `50.0`, `60.0`.
Như vậy, yêu cầu phân trang đã được chuyển thành câu truy vấn có phần giới hạn dữ liệu. Database không cần trả toàn bộ 10 bản ghi về ứng dụng như cách lấy danh sách rồi mới dùng `subList()`.
Trường hợp 2: Lấy toàn bộ dữ liệu rồi chia trang trong Java**
Mình gọi:
```java
List<Book> books =
    bookRepository.findAll(Sort.by("price").ascending());

List<Book> pageBooks = books.subList(3, 6);
```
Trong demo, Hibernate thực thi một câu `SELECT` lấy toàn bộ 10 bản ghi. Sau khi danh sách được trả về ứng dụng, Java mới lấy ba phần tử bằng `subList(3, 6)`.
Cách này vẫn cho ra danh sách của phần trang cần xem, nhưng trước đó ứng dụng đã phải nhận toàn bộ kết quả truy vấn.
Trường hợp 3: Yêu cầu trang vượt quá số trang hiện có
Mình gọi:

```java
PageRequest.of(99, 3)
```
Với 10 bản ghi và mỗi trang có 3 bản ghi, kết quả quan sát được là:
- `page.getContent()` trả về danh sách rỗng.
- `totalElements = 10`.
- `totalPages = 4`.
- `hasNext() = false`.

Trong trường hợp này, việc yêu cầu một trang không có dữ liệu không làm phát sinh exception trong demo.
4.3. Kết luận về phân trang ở Database
Theo kết quả thử nghiệm, khi dùng `Pageable`, Database chỉ trả về số bản ghi thuộc trang được yêu cầu. Còn khi dùng `findAll()` rồi `subList()`, ứng dụng nhận toàn bộ dữ liệu trước khi cắt danh sách.
Vì vậy, với dữ liệu lớn, nên thực hiện phân trang ở Database để hạn chế lượng dữ liệu truyền về ứng dụng và lượng dữ liệu cần giữ trong bộ nhớ.
Database cũng có thể sử dụng index phù hợp để hỗ trợ điều kiện lọc và sắp xếp. Tuy nhiên, không phải cứ thêm `OFFSET` là truy vấn sẽ nhanh hơn. Hiệu năng còn phụ thuộc vào câu query, index, cách sắp xếp và Database đang sử dụng.
 4.4. Pageable, Page, Slice và List
- `Pageable`: Interface chứa thông tin phân trang và sắp xếp, gồm số trang, kích thước trang và `Sort`.
- `PageRequest`: Class triển khai `Pageable`, thường dùng để tạo yêu cầu phân trang bằng `PageRequest.of(page, size, sort)`.
- `Page<T>`: Chứa dữ liệu của trang hiện tại và thông tin như tổng số bản ghi, tổng số trang. Để có thông tin tổng, Spring Data có thể cần chạy thêm truy vấn `COUNT`.
- `Slice<T>`: Cho biết có trang tiếp theo hay không. Spring Data thường lấy thêm một bản ghi so với `size` để kiểm tra còn dữ liệu hay không, nên không cần tính tổng số bản ghi như `Page`.
- `List<T>` kết hợp với `Pageable`: Chỉ trả về danh sách trong phạm vi trang được yêu cầu, nhưng không có metadata như tổng số bản ghi và tổng số trang.
Trong demo của mình, `Page<Book>` thực thi hai câu SQL. Đây là kết quả của lần thử nghiệm đó, không nên hiểu rằng mọi truy vấn dùng `Page` đều luôn chạy chính xác hai câu SQL. Số câu truy vấn thực tế còn phụ thuộc vào cách Spring Data xử lý kết quả và việc có cần thực hiện truy vấn đếm hay không.
4.5. Một số điểm cần nhớ
- `PageRequest.of(0, 10)` là trang đầu tiên, tối đa 10 bản ghi.
- `PageRequest.of(1, 10)` là trang thứ hai.
- Công thức tính vị trí bắt đầu lấy dữ liệu:
  `OFFSET = page * size`
- `Page` phù hợp khi giao diện cần tổng số bản ghi hoặc tổng số trang.
- `Slice` phù hợp khi chỉ cần biết còn dữ liệu để tải tiếp hay không.
- `List` kết hợp `Pageable` phù hợp khi chỉ cần danh sách trong một trang và không cần metadata phân trang.
Bước 5. Điều còn thắc mắc và hướng áp dụng
Điều còn thắc mắc
Khi dữ liệu rất lớn và người dùng chuyển đến một trang rất sâu, giá trị `OFFSET` có thể lớn. Database vẫn phải xử lý việc bỏ qua các bản ghi trước vị trí cần lấy, nên truy vấn có thể chậm.
Mình cần tìm hiểu thêm về Keyset Pagination hoặc Cursor-based Pagination. Cách này dùng giá trị của bản ghi cuối cùng ở trang trước làm mốc để lấy trang tiếp theo, thay vì bỏ qua một số lượng lớn bản ghi bằng `OFFSET`.
Một phần khác cần tìm hiểu khi thực hành buổi chiều là Spring MVC nhận các tham số `page`, `size`, `sort` từ URL và chuyển thành `Pageable` như thế nào khi dùng `@PageableDefault`.
Áp dụng vào project
Áp dụng vào project `Ngay-3` (`book-api`) với tính năng tìm sách theo tác giả có phân trang.
Các phần dự kiến cần làm:
- `BookRepository`: thêm phương thức tìm sách theo tác giả và nhận `Pageable`.
- `BookService`: gọi Repository và trả kết quả tìm kiếm.
- `BookController`: nhận `author`, `page`, `size`, `sort` từ request.
- Viết ít nhất một test để kiểm tra điều kiện tìm kiếm và kết quả phân trang.