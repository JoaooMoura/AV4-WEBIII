# AutoBots

Para rodar no Linux:

```bash
chmod +x mvnw
./mvnw clean install
./mvnw spring-boot:run
```

A API vai rodar em:

```text
http://localhost:8080
```

Login:

```text
admin / 123456
gerente / 123456
vendedor / 123456
cliente / gswpiorcliente
```

Login pela API:

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"nomeUsuario":"admin","senha":"123456"}'
```
