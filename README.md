# AndroidCalculator
> Ứng dụng Calculator - Lập trình trên thiết bị di động

![Main Screen](screenshot-gif.gif?raw=true "Main Screen")

## Tính năng

- **Máy tính cơ bản (Standard)**: Hỗ trợ cộng, trừ, nhân, chia, căn bậc hai, bình phương, nghịch đảo, phần trăm, đổi dấu và lưu lịch sử tính toán bằng SQLite.
- **Máy tính khoa học (Scientific)**: Hỗ trợ chế độ `DEG`/`RAD`, lượng giác (`sin`, `cos`, `tan`, `asin`, `acos`, `atan`), logarit (`log`, `ln`), lũy thừa (`x²`, `x³`, `x^y`, `10^x`, `e^x`), căn bậc `n`, giai thừa (`n!`), `Mod`, `Exp`, chuyển đổi `dms`/`deg`, hằng số `π`.
- **Máy tính lập trình viên (Programmer)**: Hỗ trợ chuyển đổi thời gian thực giữa `HEX`, `DEC`, `OCT`, `BIN` (số nguyên 64-bit), phép toán bitwise (`AND`, `OR`, `XOR`, `NOT`, `Lsh`, `Rsh`, `RoL`, `RoR`), ngoặc đơn và các phép tính `+`, `-`, `×`, `÷`.
- **Tính toán ngày tháng (Date Calculation)**: Tính khoảng cách giữa 2 ngày (năm, tháng, ngày và tổng số ngày) và cộng/trừ năm, tháng, ngày tự động.
- **Chuyển đổi tiền tệ (Currency)**: Tra cứu tỷ giá trực tuyến qua API, lưu cache và tự động dùng tỷ giá tham chiếu khi ngoại tuyến.
- **Chuyển đổi đơn vị**: Thể tích, Độ dài, Khối lượng, Nhiệt độ, Năng lượng, Diện tích, Tốc độ, Thời gian, Công suất, Dữ liệu, Áp suất, Góc.

## Yêu cầu build

- JDK 17+
- Android SDK (`compileSdk 36`, `minSdk 21`, AndroidX)
- Gradle 9.7.1 / Android Gradle Plugin 9.2.1

## Chạy kiểm thử & build

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

## Tác giả

La Quốc Thắng - quocthang_0507@yahoo.com.vn
