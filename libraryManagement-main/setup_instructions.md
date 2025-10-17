# PostgreSQL LIBRARY Database Setup

## Prerequisites
- PostgreSQL installed on your system
- Access to PostgreSQL command line (psql) or pgAdmin

## Setup Instructions

### Method 1: Using psql command line
```bash
# Connect to PostgreSQL as superuser
psql -U postgres

# Run the SQL script
\i create_library_db.sql
```

### Method 2: Using pgAdmin
1. Open pgAdmin
2. Connect to your PostgreSQL server
3. Right-click on "Databases" → Create → Database
4. Name: LIBRARY
5. Open Query Tool and run the contents of create_library_db.sql

## Database Structure
- **books**: Store book information
- **members**: Library member details
- **loans**: Track book borrowing
- **authors**: Author information
- **categories**: Book categories

## Next Steps
After creating the database, you can:
1. Insert sample data
2. Create indexes for better performance
3. Set up user permissions
4. Connect your BookVault application