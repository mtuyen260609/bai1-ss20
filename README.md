# SS20_B1 - JWT Security Module

Module bao mat cho he thong quan ly nhan su, dung Spring Boot, Spring Security, Spring Data JPA va JWT theo co che stateless. Ung dung tu tao schema bang Hibernate (`spring.jpa.hibernate.ddl-auto=update`) va seed 2 tai khoan mau:

- `admin / 123456` voi `ROLE_ADMIN`, `ROLE_EMPLOYEE`
- `employee / 123456` voi `ROLE_EMPLOYEE`

## API chinh

- `POST /api/auth/login`: xac thuc username/password, cap access token va refresh token, luu ca hai vao bang `tokens` voi `revoked=false`, `expired=false`.
- `POST /api/auth/refresh`: nhan refresh token, kiem tra chu ky JWT va trang thai trong DB, cap access token moi neu hop le.
- `POST /api/auth/logout`: thu hoi tat ca token con hieu luc cua nhan vien bang Stream API, khong hard delete du lieu token.
- `GET /api/employees/me`: API nghiep vu mau, yeu cau access token hop le.

## Cau truc package

```text
com.demo.ss20_b1
├── config
├── controller
├── exception
├── model
│   ├── dto
│   │   ├── request
│   │   └── response
│   ├── entity
│   └── enums
├── repository
├── security
│   ├── config
│   ├── jwt
│   └── principal
└── service
    └── impl
```

## Bao cao ngan

Access token duoc dung de truy cap API nghiep vu trong thoi gian ngan, vi du 15 phut. Payload access token co username, employeeId va danh sach role; danh sach role duoc trich xuat bang Stream API. Refresh token co vong doi dai hon, vi du 7 ngay, chi dung de xin access token moi khi access token het han. Client nen luu access token trong bo nho tam thoi, con refresh token nen luu o noi an toan hon nhu HttpOnly cookie hoac secure storage tuy loai client.

Neu access token bi lo, ke tan cong chi co cua so tan cong ngan, nhung van co the goi API cho den khi token het han. Vi he thong luu access token vao bang `tokens` va filter bat buoc kiem tra `revoked/expired`, logout co the vo hieu hoa access token ngay lap tuc du JWT chua het han. Neu refresh token bi lo, rui ro lon hon vi ke tan cong co the xin access token moi trong nhieu ngay. Bang `tokens` giam rui ro nay bang cach chi chap nhan refresh token ton tai trong DB, chua expired va chua revoked; khi logout hoac phat hien refresh token het han/khong hop le, he thong danh dau revoked/expired thay vi xoa cung de giu vet audit.

## Chay thu

Can co MySQL local va database/user dung theo `src/main/resources/application.properties`. Sau do chay:

```bash
./gradlew bootRun
```

Dung file `api-test.http` de test kich ban: login -> goi API -> refresh -> goi API bang token moi -> logout -> goi lai bang token cu va nhan 401.
