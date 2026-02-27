-- Удаляем старую таблицу orders если она существует (ВНИМАНИЕ: удалит все данные!)
DROP TABLE IF EXISTS orders;

-- Создание таблицы заказов с привязкой к клиенту
CREATE TABLE orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    client_id INT NOT NULL,
    object_address VARCHAR(255) NOT NULL,
    facade_area DOUBLE NOT NULL,
    needs_montage BOOLEAN DEFAULT FALSE,
    needs_insulation BOOLEAN DEFAULT FALSE,
    installment BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE
);
