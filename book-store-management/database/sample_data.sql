USE bookstore_db;

INSERT INTO categories (category_name, description) VALUES
    ('Programming', 'Practical guides to writing, understanding, and improving software.'),
    ('Database', 'Data modeling, SQL, and the systems that keep information useful.'),
    ('Web Development', 'A thoughtful introduction to building for the web.'),
    ('Computer Science', 'Foundations, algorithms, and the ideas behind computing.'),
    ('Fiction', 'Stories that open a door into another life.'),
    ('Science', 'Clear, curious explorations of the natural world.'),
    ('Business', 'Ideas for building teams, products, and sustainable work.'),
    ('Self Development', 'Tools for learning, focus, and a more considered life.')
ON DUPLICATE KEY UPDATE description = VALUES(description);

-- Demo password for the administrator: BookstoreDemo!2026
-- Demo password for each reader: ReaderDemo!2026
-- These seeded accounts are for local learning only. Do not use them in production.
INSERT INTO users (name, email, password, phone, address, role) VALUES
    ('Paper & Pine Admin', 'admin@bookstore.local',
     'pbkdf2$120000$0123456789abcdef0123456789abcdef$4ddd28680436914abcc817ed8637afccc327e18b571ef083bd9ea1b6817f1197',
     '9000000000', 'Paper & Pine Bookshop', 'ADMIN'),
    ('Aarav Mehta', 'aarav.reader@example.com',
     'pbkdf2$120000$0123456789abcdef0123456789abcdef$ca54ead6d3cb5384f8d50589f31074537540ffd276385b7ce02cb46b450c683f',
     '9000000001', 'Bengaluru, Karnataka', 'CUSTOMER'),
    ('Mira Shah', 'mira.reader@example.com',
     'pbkdf2$120000$0123456789abcdef0123456789abcdef$ca54ead6d3cb5384f8d50589f31074537540ffd276385b7ce02cb46b450c683f',
     '9000000002', 'Mumbai, Maharashtra', 'CUSTOMER'),
    ('Devika Iyer', 'devika.reader@example.com',
     'pbkdf2$120000$0123456789abcdef0123456789abcdef$ca54ead6d3cb5384f8d50589f31074537540ffd276385b7ce02cb46b450c683f',
     '9000000003', 'Chennai, Tamil Nadu', 'CUSTOMER'),
    ('Kabir Rao', 'kabir.reader@example.com',
     'pbkdf2$120000$0123456789abcdef0123456789abcdef$ca54ead6d3cb5384f8d50589f31074537540ffd276385b7ce02cb46b450c683f',
     '9000000004', 'Hyderabad, Telangana', 'CUSTOMER'),
    ('Ananya Bose', 'ananya.reader@example.com',
     'pbkdf2$120000$0123456789abcdef0123456789abcdef$ca54ead6d3cb5384f8d50589f31074537540ffd276385b7ce02cb46b450c683f',
     '9000000005', 'Kolkata, West Bengal', 'CUSTOMER')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9780132350884', 'Clean Code', 'Robert C. Martin', category_id, 749.00, 7,
       'A practical guide to writing readable, maintainable code and making better decisions one function at a time.', 2008
FROM categories WHERE category_name = 'Programming'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9781617292231', 'Java: The Complete Reference', 'Herbert Schildt', category_id, 899.00, 3,
       'A broad, example-led reference to the Java language, its core libraries, and object-oriented programming.', 2021
FROM categories WHERE category_name = 'Programming'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9780134685991', 'Effective Java', 'Joshua Bloch', category_id, 679.00, 6,
       'Focused practices for writing robust, maintainable Java, from object creation to concurrency and lambdas.', 2018
FROM categories WHERE category_name = 'Programming'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9781492057611', 'Learning SQL', 'Alan Beaulieu', category_id, 549.00, 4,
       'A friendly, hands-on introduction to querying relational databases with clear examples and exercises.', 2020
FROM categories WHERE category_name = 'Database'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9780133970777', 'Database System Concepts', 'Abraham Silberschatz', category_id, 999.00, 2,
       'A comprehensive introduction to database design, relational models, transactions, indexing, and SQL.', 2019
FROM categories WHERE category_name = 'Database'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9781491950296', 'Designing Data-Intensive Applications', 'Martin Kleppmann', category_id, 899.00, 8,
       'A rigorous, approachable look at the ideas behind reliable, scalable, and maintainable data systems.', 2017
FROM categories WHERE category_name = 'Database'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9781098127445', 'Learning Web Design', 'Jennifer Niederst Robbins', category_id, 799.00, 5,
       'An illustrated introduction to HTML, CSS, responsive layouts, and the craft of making websites.', 2023
FROM categories WHERE category_name = 'Web Development'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9781492056812', 'CSS in Depth', 'Keith J. Grant', category_id, 699.00, 3,
       'A practical deep dive into the layout, typography, selectors, and modern visual tools in CSS.', 2018
FROM categories WHERE category_name = 'Web Development'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9781118907443', 'HTML and CSS', 'Jon Duckett', category_id, 599.00, 0,
       'A visual, approachable guide to the structure of web pages and the styles that bring them to life.', 2014
FROM categories WHERE category_name = 'Web Development'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9780262046305', 'Introduction to Algorithms', 'Thomas H. Cormen', category_id, 1299.00, 6,
       'A thorough guide to algorithms, data structures, analysis, and the mathematical ideas that connect them.', 2022
FROM categories WHERE category_name = 'Computer Science'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9780262033848', 'The Pragmatic Programmer', 'David Thomas', category_id, 749.00, 7,
       'Timeless habits for building software with care, taking responsibility, and learning throughout a career.', 2019
FROM categories WHERE category_name = 'Computer Science'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9780062316097', 'Sapiens', 'Yuval Noah Harari', category_id, 499.00, 9,
       'A wide-ranging story of humankind that follows the forces, beliefs, and accidents shaping our shared history.', 2015
FROM categories WHERE category_name = 'Science'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9780393356182', 'The Gene', 'Siddhartha Mukherjee', category_id, 649.00, 4,
       'A human history of heredity that moves between scientific discoveries and the lives shaped by them.', 2017
FROM categories WHERE category_name = 'Science'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9780735211292', 'Atomic Habits', 'James Clear', category_id, 499.00, 10,
       'A practical framework for building better habits through small, repeatable changes to daily routines.', 2018
FROM categories WHERE category_name = 'Self Development'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9780143127741', 'Deep Work', 'Cal Newport', category_id, 449.00, 2,
       'A clear case for focused work and a set of habits for protecting attention in a distracted world.', 2016
FROM categories WHERE category_name = 'Self Development'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9780735219106', 'The Lean Startup', 'Eric Ries', category_id, 549.00, 5,
       'A method for testing ideas, learning from customers, and reducing waste while building new products.', 2011
FROM categories WHERE category_name = 'Business'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9780307887894', 'Thinking, Fast and Slow', 'Daniel Kahneman', category_id, 599.00, 4,
       'A tour through the two modes of thought that shape our judgments, choices, and everyday assumptions.', 2011
FROM categories WHERE category_name = 'Business'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9780061120084', 'To Kill a Mockingbird', 'Harper Lee', category_id, 399.00, 6,
       'A novel of childhood, justice, and moral courage in a small Alabama town.', 1960
FROM categories WHERE category_name = 'Fiction'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9780141439518', 'Pride and Prejudice', 'Jane Austen', category_id, 299.00, 8,
       'A sharp, warm comedy of manners about family, first impressions, and the possibility of changing one’s mind.', 1813
FROM categories WHERE category_name = 'Fiction'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9780374533557', 'The Midnight Library', 'Matt Haig', category_id, 399.00, 3,
       'A quietly hopeful story about the many lives a person might live and the small choices that make a life.', 2020
FROM categories WHERE category_name = 'Fiction'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);

INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year)
SELECT '9780143126560', 'The Design of Everyday Things', 'Don Norman', category_id, 549.00, 5,
       'A classic exploration of how thoughtful design makes everyday objects easier to understand and use.', 2013
FROM categories WHERE category_name = 'Computer Science'
ON DUPLICATE KEY UPDATE title = VALUES(title), author = VALUES(author), category_id = VALUES(category_id),
    price = VALUES(price), stock_quantity = VALUES(stock_quantity), description = VALUES(description), published_year = VALUES(published_year);
