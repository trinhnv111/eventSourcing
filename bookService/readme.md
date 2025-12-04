Book Service – CQRS + Event Sourcing (Axon Framework)

Hệ thống được xây dựng dựa trên kiến trúc CQRS (Command–Query Responsibility Segregation) kết hợp Event Sourcing, 
sử dụng Axon Framework nhằm đảm bảo khả năng mở rộng, phục hồi trạng thái theo thời gian và tách biệt hoàn toàn luồng ghi–đọc dữ liệu.

🏛 Kiến trúc tổng quan
┌─────────────────────────────────────────────────────────────────────────────┐
│                                  CLIENT                                      │
│                    (REST API: POST, PUT, DELETE, GET)                       │
└─────────────────────────────┬───────────────────────────────────────────────┘
│
┌───────────────────┴───────────────────┐
│                                       │
▼                                       ▼
┌─────────────────────────┐           ┌─────────────────────────┐
│    COMMAND SIDE         │           │     QUERY SIDE          │
│    (Write Operations)   │           │     (Read Operations)   │
├─────────────────────────┤           ├─────────────────────────┤
│  ┌───────────────────┐  │           │  ┌───────────────────┐  │
│  │ CommandController │  │           │  │  QueryController  │  │
│  │ POST/PUT/DELETE   │  │           │  │    GET /books     │  │
│  └─────────┬─────────┘  │           │  └─────────┬─────────┘  │
│            │            │           │            │            │
│            ▼            │           │            ▼            │
│  ┌───────────────────┐  │           │  ┌───────────────────┐  │
│  │  CommandGateway   │  │           │  │   QueryGateway    │  │
│  │    .send()        │  │           │  │     .query()      │  │
│  └─────────┬─────────┘  │           │  └─────────┬─────────┘  │
│            │            │           │            │            │
│            ▼            │           │            ▼            │
│  ┌───────────────────┐  │           │  ┌───────────────────┐  │
│  │  BookAggregate    │  │           │  │   QueryHandler    │  │
│  │ @CommandHandler   │  │           │  │  @QueryHandler    │  │
│  └─────────┬─────────┘  │           │  └─────────┬─────────┘  │
│            │            │           │            │            │
│            ▼            │           │            ▼            │
│  ┌───────────────────┐  │           │  ┌───────────────────┐  │
│  │ AggregateLifecycle│  │           │  │  BookViewRepo     │  │
│  │    .apply()       │  │           │  │   .findAll()      │  │
│  └─────────┬─────────┘  │           │  └─────────┬─────────┘  │
└────────────┼────────────┘           └────────────┼────────────┘
│                                     │
▼                                     ▼
┌─────────────────────────┐           ┌─────────────────────────┐
│      EVENT STORE        │           │    READ DATABASE        │
│   (domain_event_entry)  │           │     (book_view)         │
│                         │           │                         │
│  - aggregateIdentifier  │           │  - bookId               │
│  - sequenceNumber       │           │  - title                │
│  - payload (event)      │           │  - author               │
│  - timestamp            │           │  - price                │
└─────────┬───────────────┘           └─────────────────────────┘
│                                     ▲
│         ┌───────────────────┐       │
└────────►│  BookProjection   ├───────┘
│  @EventHandler    │
│                   │
│ - on(Created)     │
│ - on(Updated)     │
│ - on(Deleted)     │
└───────────────────┘

🔥 Command Flow (Create Book)
Step	Component	Action
1	Client	Gửi POST /api/v1/books
2	CommandController	Tạo CreateBookCommand
3	CommandGateway	send(command) đến Axon
4	BookAggregate	@CommandHandler nhận Command & apply(BookCreatedEvent)
5	Event Store	Lưu event domain_event_entry
6	EventSourcingHandler	Cập nhật state Aggregate
7	BookProjection	@EventHandler sync Read DB
🔎 Query Flow (Get Books)
Step	Component	Action
1	Client	Gửi GET /api/v1/books
2	QueryController	Tạo GetAllBooksQuery
3	QueryGateway	.query()
4	QueryHandler	Lấy dữ liệu từ BookViewRepository
5	Read Database	Trả về kết quả cho client
💡 Key Insight
Event Store	Read Database
Lưu toàn bộ sự kiện (không mất lịch sử)	Chỉ lưu dữ liệu tối ưu cho truy vấn
Là nguồn dữ liệu sự thật duy nhất	Nhanh phục vụ GET / tìm kiếm
Có thể rebuild lại state Aggregate bất cứ lúc nào	Không ảnh hưởng write side