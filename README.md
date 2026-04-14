# Mini Project - RetailFlow Business Portal

A dynamic web application for basic retail business operations.

## Business Functionality

- Product inventory management
  - Add products
  - Search products
  - Update stock
- Sales processing
  - Select product and quantity
  - Validate stock availability
  - Generate sale transaction
  - Deduct inventory automatically
- Dashboard analytics
  - Total products
  - Total stock units
  - Low stock count
  - Today's revenue

## Technologies Used

- HTML, CSS, JavaScript for frontend
- XML (`web.xml`) for web app configuration
- Servlet and JSP for backend and views
- MySQL for persistent storage
- JDBC for database operations

## Project Structure

- `src/main/java/com/miniproject/servlet` - Controller layer
- `src/main/java/com/miniproject/service` - Business logic
- `src/main/java/com/miniproject/dao` - Data access layer
- `src/main/java/com/miniproject/model` - Data models
- `src/main/webapp/WEB-INF/views` - JSP pages
- `src/main/webapp/assets` - CSS and JS assets
- `database/schema.sql` - MySQL schema and sample data

## Setup Steps

1. Create database and tables:
   - Run `database/schema.sql` in MySQL.

2. Configure database credentials:
   - Edit `src/main/resources/db.properties` with your MySQL username and password.

3. Build WAR:
   - Open terminal in `Mini Project`.
   - Run:
     ```bash
     mvn clean package
     ```

4. Deploy WAR:
   - WAR file is generated at `target/mini-business-portal.war`.
   - Deploy it on Apache Tomcat 10+.

5. Open application:
   - `http://localhost:8080/mini-business-portal/`

## Notes

- This project is built to demonstrate dynamic business logic from the curriculum stack.
- Additional modules using Struts, Angular, EJB, or PHP can be integrated as future extensions.
