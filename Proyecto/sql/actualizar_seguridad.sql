-- Ejecutar una vez en una base existente antes de cifrar nombres nuevos.
-- La instalación nueva mediante restaurante.sql ya tiene la columna ampliada.
-- Configurar RESTAURANTE_CLAVE_DATOS con una clave aleatoria de 32 bytes en Base64
-- antes de iniciar la aplicación. Usar la misma clave en cada cliente y conservarla
-- fuera del proyecto y de la base. En Registros > Personal, usar Cifrar nombres
-- para proteger los registros anteriores.
USE `restaurante`;

ALTER TABLE `personal` MODIFY `nombre_completo` VARCHAR(700) NOT NULL;
