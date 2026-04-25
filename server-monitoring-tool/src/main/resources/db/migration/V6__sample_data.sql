-- Query de ejemplo: verificación de espacio en disco (solo SQL Server)
INSERT INTO query_catalog (name, description, sql_text, target_db_type, active, display_order)
VALUES (
    'disk_space_check',
    'Verifica espacio disponible en disco en todos los volúmenes',
    'SELECT volume_mount_point, total_bytes, available_bytes, (available_bytes * 100.0 / total_bytes) AS pct_free FROM sys.dm_os_volume_stats(1,1)',
    'SQLSERVER',
    1,
    1
);
