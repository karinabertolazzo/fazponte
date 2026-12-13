SELECT
    (SELECT COUNT(*) FROM fazponte.usuario) AS usuarios,
    (SELECT COUNT(*) FROM fazponte.ong) AS ongs,
    (SELECT COUNT(*) FROM fazponte.campanha) AS campanhas,
    (SELECT COUNT(*) FROM fazponte.cartinha) AS cartinhas;