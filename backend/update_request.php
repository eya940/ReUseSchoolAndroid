<?php
header("Content-Type: application/json; charset=UTF-8");
require_once "db.php";

if ($_SERVER["REQUEST_METHOD"] == "POST") {

    $request_id = $_POST["request_id"] ?? "";
    $owner_id = $_POST["owner_id"] ?? "";
    $status = $_POST["status"] ?? "";

    if (!$request_id || !$owner_id ||
        !in_array($status, ["acceptee", "refusee"])) {
        echo json_encode([
            "success" => false,
            "message" => "Informations invalides"
        ]);
        exit;
    }

    try {
        $conn->beginTransaction();

        $sql = "SELECT r.id, r.status, p.id AS product_id,
                       p.status AS product_status
                FROM requests r
                INNER JOIN products p ON r.product_id = p.id
                WHERE r.id = ? AND p.user_id = ?
                FOR UPDATE";

        $stmt = $conn->prepare($sql);
        $stmt->execute([$request_id, $owner_id]);
        $request = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!$request || $request["status"] != "en attente") {
            $conn->rollBack();

            echo json_encode([
                "success" => false,
                "message" => "Demande introuvable ou déjà traitée"
            ]);
            exit;
        }

        if ($status == "acceptee") {

            if ($request["product_status"] != "disponible") {
                $conn->rollBack();

                echo json_encode([
                    "success" => false,
                    "message" => "Produit déjà réservé"
                ]);
                exit;
            }

            $updateProduct = $conn->prepare(
                "UPDATE products SET status = 'reserve'
                 WHERE id = ?"
            );
            $updateProduct->execute([$request["product_id"]]);

            $updateOthers = $conn->prepare(
                "UPDATE requests SET status = 'refusee'
                 WHERE product_id = ? AND id != ?
                 AND status = 'en attente'"
            );
            $updateOthers->execute([
                $request["product_id"],
                $request_id
            ]);
        }

        $updateRequest = $conn->prepare(
            "UPDATE requests SET status = ?
             WHERE id = ?"
        );
        $updateRequest->execute([$status, $request_id]);

        $conn->commit();

        echo json_encode([
            "success" => true,
            "message" => "Demande mise à jour avec succès"
        ]);

    } catch (PDOException $e) {
        if ($conn->inTransaction()) {
            $conn->rollBack();
        }

        echo json_encode([
            "success" => false,
            "message" => "Erreur lors du traitement"
        ]);
    }

} else {
    echo json_encode([
        "success" => false,
        "message" => "Méthode non autorisée"
    ]);
}
?>
