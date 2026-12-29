-- Регистрирует игры в базе хаба. Можно запускать повторно.
-- После этого перезапустите Java: DataInitializer создаст достижения.
INSERT INTO games (code, name, description, enabled) VALUES
  ('blackjack', 'Блэкджек', 'Блэкджек против дилера', true),
  ('durak', 'Дурак', 'Подкидной дурак против бота', true)
ON CONFLICT (code) DO NOTHING;
