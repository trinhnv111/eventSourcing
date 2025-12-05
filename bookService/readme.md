# 📚 Book Service – CQRS + Event Sourcing with Axon Framework

Hệ thống được thiết kế dựa trên kiến trúc **CQRS (Command–Query Responsibility Segregation)** kết hợp **Event Sourcing**, sử dụng **Axon Framework** nhằm:

✔ Tách biệt luồng ghi và đọc dữ liệu  
✔ Hỗ trợ mở rộng, phân tán microservice dễ dàng  
✔ Khôi phục trạng thái dựa trên event log bất cứ lúc nào  
✔ Lưu lại toàn bộ lịch sử thay đổi của dữ liệu

---

## 🔥 Hai cách tiếp cận khi phát triển Axon CQRS/ES

### Cách 1 — Event-First (Khuyến nghị) 🌟
> Xác định các Events trước → Command → Aggregate → Repository → Projection → Controller

| Step | Component                         | Ý nghĩa                                                        |
| ---: | --------------------------------- | -------------------------------------------------------------- |
| 1    | **Event (BookCreateEvent)**       | Mô tả *chuyện gì đã xảy ra* – trung tâm Event Sourcing         |
| 2    | **Command (CreateBookCommand)**   | Định nghĩa *yêu cầu hành động*                                 |
| 3    | **Aggregate (BookAggregate)**     | Xử lý command → apply events                                   |
| 4    | **Data (Book + Repository)**      | Model lưu ở Query DB                                           |
| 5    | **EventHandler (BookProjection)** | Lắng nghe event → cập nhật Read Model                          |
| 6    | **Controller**                    | Expose API                                                     |

### Cách 2 — Command-First
Command → Event → Aggregate → Data → Handler → Controller

---

## 🏛 Kiến trúc tổng quan

                                                   CLIENT
                 (REST API: POST / PUT / DELETE / GET)
                                       │
                ┌──────────────────────┴──────────────────────┐
                ▼                                             ▼
      ┌────────────────────────── COMMAND SIDE ──────────────────────────┐
      │                         (Write Operations)                       │
      │                                                                  │
      │   Controller  ──→  CommandGateway  ──→  Aggregate                │
      │                                  │                     │         │
      │                                  ▼                     ▼         │
      │                         AggregateLifecycle  ──→  Event Store     │
      └──────────────────────────────────────────────────────────────────┘


                ┌──────────────────────────────────────────────────────┐
                ▼                                                      ▼
      ┌──────────────────────────── QUERY SIDE ─────────────────────────┐
      │                       (Read Operations)                         │
      │                                                                 │
      │   QueryController ──→ QueryGateway                              │
      │                     │                                           │
      │                     ▼                                           │
      │               ProjectionHandler                                 │
      │                     │                                           │
      │                     ▼                                           │
      │                Read Database                                    │
      └────────────────────────────────────────────────────────────────┘

---

## 🔥 Command Flow (Tạo sách mới)

Step | Component | Action
--- | --- | ---
1 | Client | `POST /api/v1/books`
2 | CommandController | Tạo `CreateBookCommand`
3 | CommandGateway | `send(command)`
4 | Aggregate | `@CommandHandler` nhận command → `apply(BookCreatedEvent)`
5 | Event Store | Lưu event trong `domain_event_entry`
6 | EventSourcingHandler | Replay event → cập nhật state Aggregate
7 | BookProjection | `@EventHandler` cập nhật Read DB

---

## 🔎 Query Flow (Lấy danh sách sách)

Step | Component | Action
--- | --- | ---
1 | Client | `GET /api/v1/books`
2 | QueryController | Emit `GetAllBooksQuery`
3 | QueryGateway | `.query()`
4 | QueryHandler | Lấy dữ liệu từ `BookViewRepository`
5 | Read DB | Trả kết quả về client

---

## 💡 Key Insight

| Event Store (Write) | Read Database (Query) |
| --- | --- |
| Lưu toàn bộ sự kiện, không mất lịch sử | Chỉ lưu dữ liệu tối ưu cho truy vấn |
| Là nguồn dữ liệu sự thật duy nhất | GET/Search cực nhanh |
| Có thể rebuild lại aggregate | Không ảnh hưởng write side |

---

## 🏁 Conclusion

✔ CQRS tách biệt rõ command & query  
✔ Event Sourcing lưu lịch sử đầy đủ, dễ replay state  
✔ Axon Framework giúp xử lý event flow chuẩn mực & dễ mở rộng

