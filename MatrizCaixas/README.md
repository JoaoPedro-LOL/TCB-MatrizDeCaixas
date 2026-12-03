Colocar isso no mysql
CREATE USER IF NOT EXISTS 'aluno'@'localhost' IDENTIFIED BY 'aluno';
CREATE DATABASE IF NOT EXISTS matriz_caixas;
GRANT ALL PRIVILEGES ON matriz_caixas.* TO 'aluno'@'localhost';