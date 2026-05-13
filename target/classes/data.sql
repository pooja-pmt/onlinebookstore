-- ============================================
-- ONLINE BOOKSTORE - SEED DATA
-- ============================================

-- Sample users (password = "password123" hashed with BCrypt)
INSERT INTO users (username, email, password, role) VALUES
('admin',   'admin@bookstore.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN'),
('john',    'john@example.com',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER'),
('alice',   'alice@example.com',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER');

-- Books
INSERT INTO books (title, author, description, price, genre, stock) VALUES
('The Great Gatsby',
 'F. Scott Fitzgerald',
 'Set in the Jazz Age on Long Island, the novel depicts narrator Nick Carraway''s interactions with mysterious millionaire Jay Gatsby and Gatsby''s obsession to reunite with his former lover, Daisy Buchanan. A timeless exploration of the American Dream.',
 12.99, 'Classic', 25),

('To Kill a Mockingbird',
 'Harper Lee',
 'The unforgettable novel of a childhood in a sleepy Southern town and the crisis of conscience that rocked it. Through the young eyes of Scout and Jem Finch, Harper Lee explores the issues of race and class in the deep American South.',
 14.99, 'Classic', 30),

('1984',
 'George Orwell',
 'A startling and haunting vision of the world that changed the landscape of modern fiction. A dystopian novel about the dangers of totalitarianism, surveillance, and mind control under an oppressive regime led by Big Brother.',
 11.99, 'Dystopian', 20),

('The Hitchhiker''s Guide to the Galaxy',
 'Douglas Adams',
 'Seconds before Earth is demolished to make way for a hyperspace bypass, Arthur Dent is saved by Ford Prefect, a researcher for the revised Guide. Together they embark on a wildly improbable journey through space.',
 13.49, 'Science Fiction', 15),

('Harry Potter and the Philosopher''s Stone',
 'J.K. Rowling',
 'Harry Potter has never been the star of a Quidditch team, scoring points while riding a broom far above the ground. He knows no spells, has never helped to hatch a dragon, and has never worn a cloak of invisibility. Then Harry gets a letter from Hogwarts.',
 16.99, 'Fantasy', 50),

('The Alchemist',
 'Paulo Coelho',
 'A fable about following your dream. Paulo Coelho''s masterpiece tells the mystical story of Santiago, an Andalusian shepherd boy who yearns to travel in search of a worldly treasure as extraordinary as any ever found.',
 10.99, 'Fiction', 40),

('Clean Code',
 'Robert C. Martin',
 'A handbook of agile software craftsmanship. Even bad code can function, but if code isn''t clean, it can bring a development organization to its knees. This book is a must-read for every programmer and software engineer.',
 39.99, 'Technology', 12),

('Atomic Habits',
 'James Clear',
 'No matter your goals, Atomic Habits offers a proven framework for improving every day. James Clear reveals practical strategies that will teach you exactly how to form good habits, break bad ones, and master the tiny behaviors that lead to remarkable results.',
 17.99, 'Self-Help', 35),

('The Pragmatic Programmer',
 'Andrew Hunt & David Thomas',
 'The Pragmatic Programmer cuts through the increasing specialization and technicalities of modern software development to examine the core process — thinking about what you want to do, getting it done, and delivering software that delights its users.',
 42.99, 'Technology', 18),

('Dune',
 'Frank Herbert',
 'Set on the desert planet Arrakis, Dune is the story of the boy Paul Atreides, heir to a noble family tasked with ruling an inhospitable world where the only thing of value is the spice melange. A masterwork of science fiction.',
 15.99, 'Science Fiction', 22),

('The Psychology of Money',
 'Morgan Housel',
 'Timeless lessons on wealth, greed, and happiness. Money—investing, personal finance, and business decisions—is typically taught as a math-based field, where data and formulas tell us exactly what to do. But in the real world people don''t make financial decisions on a spreadsheet.',
 16.49, 'Finance', 28),

('Educated',
 'Tara Westover',
 'An unforgettable memoir about a young girl who, kept out of school, leaves her survivalist family and goes on to earn a PhD from Cambridge University. A story about the power of education to transform and define us.',
 14.49, 'Memoir', 16);

-- Sample reviews
INSERT INTO reviews (book_id, username, rating, comment) VALUES
(1, 'alice', 5, 'A timeless masterpiece. Fitzgerald''s prose is absolutely beautiful.'),
(1, 'john',  4, 'Great story, but slow in some parts. Overall a classic worth reading.'),
(2, 'alice', 5, 'One of the best books I have ever read. Powerful and moving.'),
(3, 'john',  5, 'Chilling and prophetic. More relevant today than ever.'),
(5, 'alice', 5, 'The magic of this book never gets old. A perfect fantasy novel!'),
(7, 'john',  5, 'Every software developer should read this. Changed how I write code.'),
(8, 'alice', 4, 'Very practical advice. Helped me build better daily habits.');
