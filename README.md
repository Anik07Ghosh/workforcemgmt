# Workforce Management - Spring Boot Assignment

This Spring Boot application provides a task management API for assigning, updating, and managing tasks across staff in a logistics system.

---

## ✅ How to Run

1. Java 17 install koro.
2. Project open koro (IntelliJ or VSCode).
3. `build.gradle` sync koro.
4. Run `Application.java`.

App will run at:  
📍 `http://localhost:8080`

---

## 🔥 Main APIs

### ➕ Create task
```bash
curl -X POST http://localhost:8080/task-mgmt/create \
-H "Content-Type: application/json" \
-d '{
  "requests": [
    {
      "reference_id": 105,
      "reference_type": "ORDER",
      "task": "CREATE_INVOICE",
      "assignee_id": 1,
      "priority": "HIGH",
      "task_deadline_time": 1728192000000
    }
  ]
}'

curl -X POST http://localhost:8080/task-mgmt/assign-by-ref \
-H "Content-Type: application/json" \
-d '{
  "reference_id": 201,
  "reference_type": "ENTITY",
  "assignee_id": 5
}'


curl -X POST http://localhost:8080/task-mgmt/fetch-by-date \
-H "Content-Type: application/json" \
-d '{
  "start_date": 1672531200000,
  "end_date": 1735689599000,
  "assignee_ids": [1, 2]
}'


curl -X POST http://localhost:8080/task-mgmt/1/priority/HIGH

curl http://localhost:8080/task-mgmt/priority/HIGH

curl -X POST http://localhost:8080/task-mgmt/1/comment \
-H "Content-Type: text/plain" \
-d "Please complete by EOD."

