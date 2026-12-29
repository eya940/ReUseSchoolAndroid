<?php
header("Content-Type: application/json; charset=UTF-8");
require_once "db.php";

if ($_SERVER["REQUEST_METHOD"] == "POST") {

    $id = $_POST["id"] ?? "";
    $user_id = $_POST["user_id"] ?? "";

    if (!$id || !$user_id) {
        echo json_encode([
            "success" => false,
            "message" => "Informations manquantes"
        ]);
        exit;
    }

    $check = $conn->prepare(
        "SELECT image FROM products WHERE id = ? AND user_id = ?"
    );
    $check->execute([$id, $user_id]);
    $product = $check->fetch(PDO::FETCH_ASSOC);

    if (!$product) {
        echo json_encode([
            "success" => false,
            "message" => "Produit introuvable ou accès refusé"
        ]);
        exit;
    }

    try {
        $conn->beginTransaction();

        $deleteRequests = $conn->prepare(
            "DELETE FROM requests WHERE product_id = ?"
        );
        $deleteRequests->execute([$id]);

        $deleteProduct = $conn->prepare(
            "DELETE FROM products WHERE id = ? AND user_id = ?"
        );
        $deleteProduct->execute([$id, $user_id]);

        $conn->commit();

        if ($product["image"] &&
            file_exists("uploads/" . $product["image"])) {
            unlink("uploads/" . $product["image"]);
        }

        echo json_encode([
            "success" => true,
            "message" => "Produit supprimé avec succès"
        ]);

    } catch (PDOException $e) {
        $conn->rollBack();

        echo json_encode([
            "success" => false,
            "message" => "Erreur lors de la suppression"
        ]);
    }

} else {
    echo json_encode([
        "success" => false,
        "message" => "Méthode non autorisée"
    ]);
}
?>
