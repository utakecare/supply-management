-- Задание №1. 

WITH ordered AS (SELECT n_pp,
                        datename,
                        mode,
                        value,
                        LAG(value, 1, 0) OVER (
                            PARTITION BY mode
                            ORDER BY datename, n_pp
                            ) AS prev_value
                 FROM gear_state),
     grouped AS (SELECT *,
                        SUM(CASE
                                WHEN value = 1 AND prev_value = 0 THEN 1
                                ELSE 0
                            END) OVER (
                            PARTITION BY mode
                            ORDER BY datename, n_pp
                            ) AS period_id
                 FROM ordered),
     periods AS (SELECT mode,
                        MIN(datename) FILTER (WHERE value = 1) AS start_time,
                        MIN(datename) FILTER (WHERE value = 0) AS end_time
                 FROM grouped
                 WHERE period_id > 0
                 GROUP BY mode, period_id)
SELECT mode                                          AS "Режим работы",
       GREATEST(start_time, :date_from)              AS "Дата и время начала",
       LEAST(COALESCE(end_time, :date_to), :date_to) AS "Дата и время окончания"
FROM periods
WHERE start_time <= :date_to
  AND COALESCE(end_time, :date_to) >= :date_from
ORDER BY mode, start_time;



-- Задание №2

-- 1) Проанализировать состав таблиц, определить связи между ними и индексы.
Department.ID — первичный ключ, уникальный индекс.

Employee.ID — первичный ключ, уникальный индекс.

Employee.DEPARTMENT_ID — внешний ключ на Department.ID, обычный индекс для поиска сотрудников отдела.

Employee.CHIEF_ID — внешний ключ на Employee.ID, обычный индекс для поиска подчинённых.


-- 2) Написать запросы, которые покажут, что в предполагаемых уникальных индексах нет дублирующих записей;

SELECT id, COUNT(*)
FROM department
GROUP BY id
HAVING COUNT(*) > 1;


SELECT id, COUNT(*)
FROM employee
GROUP BY id
HAVING COUNT(*) > 1;


-- 3) Написать запрос, который выполнит присвоение дублирующим элементам новые уникальные значения;
-- Вообще выглядит так, что исправить нормально такой дефект можно только вручную. 
-- Например, будет 2 employee которые ссылаются на отдел с id = 1, а таких отделов в department 2 (id = 1, name = 'IT', id = 1, name = 'ADS'

WITH duplicates AS (SELECT ctid,
                           ROW_NUMBER() OVER (PARTITION BY id ORDER BY ctid) AS rn
                    FROM department)
UPDATE department d
SET id = nextval('department_id_seq')
FROM duplicates dup
WHERE d.ctid = dup.ctid
  AND dup.rn > 1;
  
  
-- 4) Выбрать руководителей, у которых непосредственный руководитель не имеет назначенного руководителя;

SELECT e.*
FROM employee e
         JOIN employee chief ON chief.id = e.chief_id
WHERE chief.chief_id IS NULL
  AND EXISTS (SELECT 1
              FROM employee sub
              WHERE sub.chief_id = e.id);
			  
			 

-- 5) Вывести 3 отдела с максимальным количеством сотрудников.

SELECT
    d.id,
    d.name,
    COUNT(e.id) AS employee_count
FROM department d
LEFT JOIN employee e ON e.department_id = d.id
GROUP BY d.id, d.name
ORDER BY employee_count DESC, d.id 
LIMIT 3;


-- 6) Вывести отделы без руководителей. 
-- Как я понял, руководитель = сотрудник, у которого есть хотя бы 1 подчиненный. 

SELECT d.id, d.name
FROM department d
WHERE NOT EXISTS (
    SELECT 1
    FROM employee e
    JOIN employee sub ON sub.chief_id = e.id
    WHERE e.department_id = d.id
);
