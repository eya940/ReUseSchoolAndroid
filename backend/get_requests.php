
<?php
header("Content-Type: application/json; charset=UTF-8");
require_once "db.php";

$user_id = $_GET["user_id"] ?? "";

if (!$user_id) {
    echo json_encode([
        "success" => false,
        "message" => "User ID obligatoire"
    ]);
    exit;
}

try {

    $sql = "SELECT
                r.id AS request_id,
                r.requester_id AS requester_id,
                r.message,
                r.status AS request_status,
                r.created_at,
                p.id AS product_id,
                p.title AS product_title,
                p.user_id AS owner_id,
                u.name AS requester_name,
                owner.name AS owner_name
            FROM requests r
            INNER JOIN products p ON r.product_id = p.id
            INNER JOIN users u ON r.requester_id = u.id
            INNER JOIN users owner ON p.user_id = owner.id
            WHERE r.requester_id = ? OR p.user_id = ?
            ORDER BY r.created_at DESC";

    $stmt = $conn->prepare($sql);
    $stmt->execute([$user_id, $user_id]);

    echo json_encode([
        "success" => true,
        "requests" => $stmt->fetchAll(PDO::FETCH_ASSOC)
    ]);

} catch (PDOException $e) {

    echo json_encode([
        "success" => false,
        "message" => "Erreur lors du chargement des demandes"
    ]);
}
?>
