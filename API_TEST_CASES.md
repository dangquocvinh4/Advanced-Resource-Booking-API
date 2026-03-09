# 🧪 API Test Cases (Postman / Swagger)

| Test Case | Method | Endpoint | Request Body (JSON) | Expected Status | Description |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Create Booking Success** | `POST` | `/api/bookings` | `{"resourceId": 1, "startTime": "2026-12-01T10:00:00", "endTime": "2026-12-01T12:00:00"}` | `200 OK` | Valid request to create a new pending reservation. |
| **Double Booking Error** | `POST` | `/api/bookings` | `{"resourceId": 1, "startTime": "2026-12-01T10:00:00", "endTime": "2026-12-01T12:00:00"}` | `409 Conflict` | Attempting to book an already occupied time slot. |
| **Invalid Time Error** | `POST` | `/api/bookings` | `{"resourceId": 1, "startTime": "2026-12-01T15:00:00", "endTime": "2026-12-01T13:00:00"}` | `400 Bad Request` | Fails `@ValidTimeRange` constraint (`endTime` is before `startTime`). |
| **Status Transition Error** | `PUT` | `/api/bookings/1/status` | `{"status": "CONFIRMED"}` | `400 Bad Request` | Trying to confirm a booking that is currently in `CANCELLED` state. |
