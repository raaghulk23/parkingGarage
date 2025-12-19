🚗 Parking Garage App — Summary
The Parking Garage App is a full-featured application that allows users to register, manage their cars, and park them in an organized parking garage. It includes user authentication, car management, parking spot selection, and tracking of currently parked vehicles.
The app includes a frontend for user interaction and a REST API backend for managing users, cars, and parking sessions.
 
🧩 Backend Features (REST API Summary)
The backend provides a REST API to support all frontend actions.
Authentication:
* Register /api/auth/register
* Login /api/auth/login
Cars:
* Get user’s cars /api/cars
* Delete car /api/cars/{id}
* Update car api/cars/{id}
Parking:
* Get available spots /api/spots/available
* Park a car /api/parking
* Get parked cars /api/parking/active
* Leave spot /api/parking/{id}/leave
Backend uses:
* User authentication
* CRUD repositories
* Validation rules
* H2 depending on environment
🏛️ Overall Workflow
1. User registers → logs in
2. User registers one or more cars
3. User selects a car, floor, and spot to park
4. App tracks which spots are occupied
5. User can leave (free the spot) at any time
6. User manages registered cars from a dedicated page

🎯 Core Purpose of the App
To simulate and manage a real parking garage system where users:
* Have personal accounts
* Register multiple vehicles
* Park cars in specific spots
* Track their parked vehicles
* Free parking spaces when leaving
 
Main Data Models (Conceptual)
These are not exact database schemas, just the main entities your API works with.
2.1 User
Represents a registered user of the app.
Fields (simplified):
* id (number)
* firstName (string)
* lastName (string)
* email (string, unique)
* password (string)
Validation:
* password (raw on register): at least 8 characters
* email: valid email format

2.2 Car
Represents a car registered by a user.
* id (number)
* userId (number, owner)
* make (string, from predefined list)
* licensePlate (string, pattern: 7 letters/numbers)
* color (string)
A user can have multiple cars.

2.3 ParkingSpot
Represents a parking spot in the garage.
* id (number)
* floor (number)
* spotNumber (number, 1–100)
* occupied (boolean)
 
3. API Endpoints
Register User
POST /api/auth/register
Request body:
{
  "firstName": "Jane",
  "lastName": "Doe",
  "email": "jane@example.com",
  "password": "mypassword"
}
Validation:
* password length ≥ 8
* email is valid format
* Email must be unique
Response (201 Created, on success):
{
  "id": 1,
  "firstName": "Jane",
  "lastName": "Doe",
  "email": "jane@example.com"
}
(Do not return the password.)
On error (e.g., email exists):
{
  "error": "EMAIL_ALREADY_USED"
}

Login
POST /api/auth/login
Request body:
{
  "email": "jane@example.com",
  "password": "mypassword"
}
Response (200 OK, on success):
{
  "user": {
    "id": 1,
    "firstName": "Jane",
    "lastName": "Doe",
    "email": "jane@example.com"
  }
}
On failure (401):
{
  "error": "INVALID_CREDENTIALS"
}

Get Current User
GET /api/auth/me (requires auth token)
Returns info about the logged-in user (used for header, showing “logged in” state).
Response:
{
  "id": 1,
  "firstName": "Jane",
  "lastName": "Doe",
  "email": "jane@example.com"
}
Get My Cars
GET /api/cars
Returns all cars belonging to the current user.
Response:
[
  {
    "id": 10,
    "make": "Toyota",
    "licensePlate": "ABC1234",
    "color": "Red"
  },
  {
    "id": 11,
    "make": "Honda",
    "licensePlate": "XYZ5678",
    "color": "Blue"
  }
]

Registering a Car
POST /api/cars
Request:
{
  "make": "Toyota",
  "licensePlate": "ABC1234",
  "color": "Red"
}
Validation:
* make: must be one from allowed list
* licensePlate: 7 letters/numbers
* color: not empty
Response (201 Created):
{
  "id": 10,
  "make": "Toyota",
  "licensePlate": "ABC1234",
  "color": "Red"
}

Delete a Car
DELETE /api/cars/{carId}
Behavior:
* Only allow deletion if the car belongs to the current user.
* Optionally check if the car is currently parked; if so, either block the delete or auto-leave first.
Response (204 No Content) if deleted.
On error (car not found or not owned):
{
  "error": "CAR_NOT_FOUND"
}
Get Available Spots
GET /api/spots/available
Request example:
GET /api/spots/available?floor=2
Response:
[
  {
    "id": 101,
    "floor": 2,
    "spotNumber": 5
  },
  {
    "id": 102,
    "floor": 2,
    "spotNumber": 6
  }
]
Alternatively, you can separate floor and spot selection logic:
* /api/floors for floors
* /api/spots?floor=2&available=true for spots on a floor

Park a Car
POST /api/parking
This is used to park a car.
Request body:
{
  "carId": 10,
  "floor": 2,
  "spotNumber": 5
}
Backend logic:
1. Check that carId belongs to the current user.
2. Find the ParkingSpot by floor + spotNumber.
3. Ensure the spot is not already occupied.
4. Mark spot as occupied = true.
Response (201 Created):
{
  "car": {
    "id": 10,
    "make": "Toyota",
    "licensePlate": "ABC1234",
    "color": "Red"
  },
  "spot": {
    "id": 101,
    "floor": 2,
    "spotNumber": 5
  },
  "startTime": "2025-12-05T15:45:00Z"
}
On error (spot in use):
{
  "error": "SPOT_ALREADY_OCCUPIED"
}

List My Parked Cars
GET /api/parking/active
Used for logged-in users with parked cars.
Response:
[
  {
    "car": {
      "id": 10,
      "make": "Toyota",
      "licensePlate": "ABC1234",
      "color": "Red"
    },
    "spot": {
      "floor": 2,
      "spotNumber": 5
    },
    "startTime": "2025-12-05T15:45:00Z"
  },
  {
   
    "car": {
      "id": 11,
      "make": "Honda",
      "licensePlate": "XYZ5678",
      "color": "Blue"
    },
    "spot": {
      "floor": 3,
      "spotNumber": 20
    },
    "startTime": "2025-12-05T16:10:00Z"
  }
]

Leave Parking Spot
DELETE /api/parking/{id}
Backend logic:
1. Check the parking belongs to the current user.
2. Mark associated spot as occupied = false.
Response (200 OK):
{
  "leftAt": "2025-12-05T17:05:00Z"
}

Error Handling (Basic Strategy)
Use HTTP status codes + simple error JSON:
* 400 Bad Request – validation errors (invalid email, plate format, etc.)
* 401 Unauthorized – missing/invalid token
* 403 Forbidden – user trying to access another user’s car/session
* 404 Not Found – car, spot, or parking session not found
* 409 Conflict – spot already occupied, duplicate plate, etc.
Example error:
{
  "error": "SPOT_ALREADY_OCCUPIED",
  "message": "Parking spot floor 2, spot 5 is already in use."
}
 


		


        