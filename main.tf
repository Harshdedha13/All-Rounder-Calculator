terraform {
  required_providers {
    appwrite = {
      source  = "appwrite/appwrite"
      version = "~> 2.9"
    }
  }
}

variable "appwrite_api_key" {
  type        = string
  sensitive   = true
  default     = "standard_e5f02d385e9d649556c5a0016eebcea5e0816dedc4f8579cb7148b5a313c82c81d9b6b9e25bc1e333732af8b818b67942bded6f0918414ddb07db9a55c955803bc9ab93003750b717f41ec1268949d1804f71e800ae5a98ca8b821cce64e3a2c4e449349108825fd814f17f40ca44d95fa55c0461c295ad6d3291ba191a134ad"
}

variable "user_password" {
  type        = string
  sensitive   = true
  default     = "Password123!"
}

provider "appwrite" {
  endpoint   = "https://sfo.cloud.appwrite.io/v1"
  project_id = "6b27849f000c121ce4a8"
  api_key    = var.appwrite_api_key
}

# 1. Create DocumentsDB Database for All Rounder Calculator
resource "appwrite_documentsdb" "calculator_db" {
  name = "AllRounderCalculatorDB"
}

# 2. Create Tasks Collection with title, status, and due_date attributes
resource "appwrite_documentsdb_collection" "tasks_collection" {
  database_id = appwrite_documentsdb.calculator_db.id
  name        = "tasks"
  enabled     = true

  attributes = jsonencode([
    {
      key      = "title"
      type     = "string"
      size     = 255
      required = true
    },
    {
      key      = "status"
      type     = "string"
      size     = 50
      required = true
    },
    {
      key      = "due_date"
      type     = "string"
      size     = 50
      required = false
    }
  ])
}

# 3. Add 5 Sample Rows (Documents)
resource "appwrite_documentsdb_document" "task_1" {
  database_id   = appwrite_documentsdb.calculator_db.id
  collection_id = appwrite_documentsdb_collection.tasks_collection.id
  id            = "task-001"
  data = jsonencode({
    title    = "Calculate grocery budget"
    status   = "Pending"
    due_date = "2026-12-25"
  })
}

resource "appwrite_documentsdb_document" "task_2" {
  database_id   = appwrite_documentsdb.calculator_db.id
  collection_id = appwrite_documentsdb_collection.tasks_collection.id
  id            = "task-002"
  data = jsonencode({
    title    = "Check fuel prices for trip"
    status   = "Completed"
    due_date = "2026-12-21"
  })
}

resource "appwrite_documentsdb_document" "task_3" {
  database_id   = appwrite_documentsdb.calculator_db.id
  collection_id = appwrite_documentsdb_collection.tasks_collection.id
  id            = "task-003"
  data = jsonencode({
    title    = "Update custom product prices"
    status   = "In Progress"
    due_date = "2026-12-22"
  })
}

resource "appwrite_documentsdb_document" "task_4" {
  database_id   = appwrite_documentsdb.calculator_db.id
  collection_id = appwrite_documentsdb_collection.tasks_collection.id
  id            = "task-004"
  data = jsonencode({
    title    = "Review monthly calculation history"
    status   = "Pending"
    due_date = "2026-12-31"
  })
}

resource "appwrite_documentsdb_document" "task_5" {
  database_id   = appwrite_documentsdb.calculator_db.id
  collection_id = appwrite_documentsdb_collection.tasks_collection.id
  id            = "task-005"
  data = jsonencode({
    title    = "Calculate liquid and solid conversions"
    status   = "Completed"
    due_date = "2026-12-20"
  })
}

# 4. Create 3 Test Users with Verified Emails
resource "appwrite_auth_user" "user_1" {
  name     = "Aarav Sharma"
  email    = "aarav.sharma@example.com"
  password = var.user_password
  status   = true
}

resource "appwrite_auth_user" "user_2" {
  name     = "Priya Patel"
  email    = "priya.patel@example.com"
  password = var.user_password
  status   = true
}

resource "appwrite_auth_user" "user_3" {
  name     = "Rahul Verma"
  email    = "rahul.verma@example.com"
  password = var.user_password
  status   = true
}

# 5. Outputs to List Users and Sign-up details
output "users" {
  value = [
    {
      name      = appwrite_auth_user.user_1.name
      email     = appwrite_auth_user.user_1.email
      id        = appwrite_auth_user.user_1.id
      signup_id = appwrite_auth_user.user_1.id
    },
    {
      name      = appwrite_auth_user.user_2.name
      email     = appwrite_auth_user.user_2.email
      id        = appwrite_auth_user.user_2.id
      signup_id = appwrite_auth_user.user_2.id
    },
    {
      name      = appwrite_auth_user.user_3.name
      email     = appwrite_auth_user.user_3.email
      id        = appwrite_auth_user.user_3.id
      signup_id = appwrite_auth_user.user_3.id
    }
  ]
  description = "List of created test users with sign-up details"
}
