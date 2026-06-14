### Register a new customer
POST http://localhost:8080/api/customers/register
Content-Type: application/json

{
  "name": "Aishu",
  "email": "aishu@example.com",
  "password": "mypassword"
}

### Login as customer
POST http://localhost:8080/api/customers/login
Content-Type: application/json

{
  "email": "aishu@example.com",
  "password": "mypassword"
}
