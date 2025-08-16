# Spring Vroom

A **Spring Boot wrapper** for the [VROOM C++ Engine](https://github.com/VROOM-Project/vroom).  
Inspired by **VROOM Express**, this project provides a structured and high-concurrency Java-based API layer to interact with the VROOM engine.

---

## ✨ Features
- ✅ Provides a **JSON API** to request VROOM optimizations
- ✅ Support for **Custom Matrix**
- ✅ **Process Builder** is used to spawn the VROOM engine as a child process
- ✅ **High concurrency** using thread pools
- ✅ Validation and structured request handling
- ✅ **GZip** compression for json responses 
- ⚠️ Currently **no support** for OSRM or other distance engines

---

## 📦 Setup & Installation

### 1. Clone the Repository
```bash
git clone https://github.com/your-username/spring-vroom.git
cd spring-vroom
```
### 2. Install Docker

Make sure Docker is installed and running. [Download Docker](https://www.docker.com/products/docker-desktop/)

### 3. Build & Run the Container
docker build -t spring-vroom .
docker run -p 8080:8080 spring-vroom

## 🚀 Usage

Once the container is running, you can send optimization requests to:

POST http://localhost:8080/api/vroom/solve

📝 Sample Request
```json
{
  "jobs": [
    {
      "id": 1,
      "location": [1.0, 1.0],
      "location_index": 1,
      "service": 300,
      "delivery": [1]
    },
    {
      "id": 2,
      "location": [2.0, 2.0],
      "location_index": 2,
      "service": 300,
      "delivery": [1]
    },
    {
      "id": 3,
      "location": [3.0, 0.0],
      "location_index": 3,
      "service": 300,
      "delivery": [1]
    }
  ],
  "vehicles": [
    {
      "id": 1,
      "start_index": 0,
      "end_index": 0,
      "capacity": [3]
    }
  ],
  "matrix": [
    [0, 1414, 2828, 3000],
    [1414, 0, 1414, 2828],
    [2828, 1414, 0, 3000],
    [3000, 2828, 3000, 0]
  ],
  "distances": [
    [0, 1000, 2000, 2500],
    [1000, 0, 1500, 2200],
    [2000, 1500, 0, 2800],
    [2500, 2200, 2800, 0]
  ],
  "options": {
    "g": false,
    "threads": 4
  }
}
```
✅ Sample Response
```json
{
  "code": 0,
  "error": null,
  "summary": {
    "cost": 8828,
    "routes": 1,
    "unassigned": 0,
    "duration": 8828,
    "distance": 7800,
    "amount": [3]
  },
  "routes": [
    {
      "vehicle": 1,
      "steps": [
        { "type": "start", "arrival": 0, "load": [3] },
        { "type": "job", "job": 3, "arrival": 3000, "load": [2] },
        { "type": "job", "job": 2, "arrival": 6300, "load": [1] },
        { "type": "job", "job": 1, "arrival": 8014, "load": [0] },
        { "type": "end", "arrival": 9728, "load": [0] }
      ]
    }
  ]
}
```
## 🏗️ Architecture

Spring Boot provides the REST API layer.

Process Builder launches the VROOM binary as a child process.

Thread pools ensure concurrent optimization requests.

## 📌 Notes

This project is not affiliated with or endorsed by the official VROOM project.

VROOM is licensed under the ISC License. Please refer to [VROOM License](https://github.com/VROOM-Project/vroom?tab=BSD-2-Clause-1-ov-file).

## 📜 License

This project is licensed under the MIT License.
Feel free to use, modify, and distribute it.

## 🙌 Acknowledgements

VROOM C++ Engine [vroom](https://github.com/VROOM-Project/vroom)

Inspired by VROOM Express [vroom-express](https://github.com/VROOM-Project/vroom-express)