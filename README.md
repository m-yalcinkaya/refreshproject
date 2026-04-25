# Refresh Token Mimarisi

Bu proje, web uygulamalarında güvenlik kimlik doğrulama işlemlerinde kullanılan JWT (JSON Web Token) ve Refresh Token mimarisinin bir uygulamasıdır.

## Teknolojiler

- **Backend**: Java 21, Spring Boot 4.0.6
- **Güvenlik**: Spring Security, JWT
- **Veritabanı**: MySQL, JPA/Hibernate
- **Build Tool**: Maven
- **Diğer**: Lombok, SLF4J

## Gereksinimler

- Java 21
- Maven 3.6+
- MySQL 8.0+




#### Kimlik Doğrulama

**Kayıt Olma**:
```bash
POST /auth/register
Content-Type: application/json

{
  "username": "testuser",
  "name": "Test",
  "surname": "User",
  "email": "test@example.com",
  "password": "password123",
  "authorities": ["ROLE_USER"]
}
```

**Giriş Yapma**:
```bash
POST /auth/login
Content-Type: application/json

{
  "username": "testuser",
  "password": "password123"
}
```

**Token Yenileme**:
```bash
POST /auth/refresh
Content-Type: application/json

{
  "refreshToken": "your_refresh_token"
}
```



## Proje Yapısı

```
ATMProject/
└── src/
    └── main/
        └── java/
            └── com.bank.ATMProject/
                ├── config/
                │   └── PasswordEncoderConfig.java
                ├── controller/
                │   └── AuthController.java
                ├── dto/
                │   ├── CreateUserRequest.java
                │   ├── LoginRequest.java
                │   ├── LogoutRequest.java
                │   └── RefreshTokenRequest.java
                ├── exception/
                │   └── GeneralExceptionHandler.java
                ├── model/
                │   ├── enums/
                │   │   └── Role.java
                │   ├── RefreshToken.java
                │   └── User.java
                ├── repository/
                │   ├── RefreshTokenRepository.java
                │   └── UserRepository.java
                ├── security/
                │   ├── JwtAuthFilter.java
                │   ├── SecurityConfig.java
                │   ├── TokenCleanupTask.java
                │   └── TokenPair.java
                ├── service/
                │   ├── JwtService.java
                │   └── UserService.java
                └── AtmProjectApplication.java
```


**Not**: Bu proje n11 backend bootcamp için geliştirilmiştir.
