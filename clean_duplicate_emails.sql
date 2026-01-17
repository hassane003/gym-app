-- Script SQL pour nettoyer les emails en doublon
-- À exécuter dans MySQL si vous avez des doublons

-- 1. Trouver les emails en doublon
SELECT email, COUNT(*) as count
FROM member
GROUP BY email
HAVING COUNT(*) > 1;

-- 2. Garder seulement le premier enregistrement et supprimer les autres
-- (Attention: vérifiez d'abord les données avant de supprimer!)

-- Pour voir les doublons avec leurs IDs:
SELECT m1.id, m1.email, m1.first_name, m1.last_name, m1.join_date
FROM member m1
INNER JOIN (
    SELECT email, MIN(id) as min_id
    FROM member
    GROUP BY email
    HAVING COUNT(*) > 1
) m2 ON m1.email = m2.email
ORDER BY m1.email, m1.id;

-- Pour supprimer les doublons (GARDER LE PLUS ANCIEN):
DELETE m1 FROM member m1
INNER JOIN (
    SELECT email, MIN(id) as min_id
    FROM member
    GROUP BY email
    HAVING COUNT(*) > 1
) m2 ON m1.email = m2.email AND m1.id > m2.min_id;

-- 3. Vérifier qu'il n'y a plus de doublons
SELECT email, COUNT(*) as count
FROM member
GROUP BY email
HAVING COUNT(*) > 1;

