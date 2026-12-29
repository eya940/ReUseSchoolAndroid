<?php
header("Content-Type: application/json; charset=UTF-8");
require_once "db.php";

if ($_SERVER["REQUEST_METHOD"] == "POST") {

    $product_id = $_POST["product_id"] ?? "";
    $requester_id = $_POST["requester_id"] ?? "";
    $message = trim($_POST["message"] ?? "");

    if (!$product_id || !$requester_id) {
        echo json_encode([
            "success" => false,
            "message" => "Informations manquantes"
        ]);
        exit;
    }

    $sql = "SELECT * FROM products
            WHERE id = ? AND status = 'disponible'";
    $stmt = $conn->prepare($sql);
    $stmt->execute([$product_id]);
    $product = $stmt->fetch(PDO::FETCH_ASSOC);

    if (!$product) {
        echo json_encode([
            "success" => false,
            "message" => "Produit non disponible"
        ]);
        exit;
    }

    if ($product["user_id"] == $requester_id) {
        echo json_encode([
            "success" => false,
            "message" => "Vous ne pouvez pas demander votre propre produit"
        ]);
        exit;
    }

    $check = $conn->prepare(
        "SELECT id FROM users WHERE id = ?"
    );
    $check->execute([$requester_id]);

    if (!$check->fetch()) {
        echo json_encode([
            "success" => false,
            "message" => "Utilisateur introuvable"
        ]);
        exit;
    }

    $check = $conn->prepare(
        "SELECT id FROM requests
         WHERE product_id = ? AND requester_id = ?
         AND status = 'en attente'"
    );
    $check->execute([$product_id, $requester_id]);

    if ($check->fetch()) {
        echo json_encode([
            "success" => false,
            "message" => "Vous avez déjà envoyé une demande"
        ]);
        exit;
    }

    $sql = "INSERT INTO requests
            (product_id, requester_id, message)
            VALUES (?, ?, ?)";

    $stmt = $conn->prepare($sql);
    $stmt->execute([$product_id, $requester_id, $message]);

    echo json_encode([
        "success" => true,
        "message" => "Demande envoyée avec succès"
    ]);

} else {
    echo json_encode([
        "success" => false,
        "message" => "Méthode non autorisée"
    ]);
}
?>
