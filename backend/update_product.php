
<?php
header("Content-Type: application/json; charset=UTF-8");
require_once "db.php";

if ($_SERVER["REQUEST_METHOD"] != "POST") {
    echo json_encode([
        "success" => false,
        "message" => "Méthode non autorisée"
    ]);
    exit;
}

$id = intval($_POST["id"] ?? 0);
$user_id = intval($_POST["user_id"] ?? 0);

$title = trim($_POST["title"] ?? "");
$description = trim($_POST["description"] ?? "");
$category = trim($_POST["category"] ?? "");
$condition_product = trim($_POST["condition_product"] ?? "");
$type = strtolower(trim($_POST["type"] ?? ""));

if (
    $id <= 0 ||
    $user_id <= 0 ||
    $title == "" ||
    $description == "" ||
    $category == "" ||
    $condition_product == "" ||
    !in_array($type, ["don", "echange"])
) {
    echo json_encode([
        "success" => false,
        "message" => "Informations invalides"
    ]);
    exit;
}

try {

    // Vérifier que le produit appartient à cet utilisateur
    $check = $conn->prepare(
        "SELECT id FROM products WHERE id = ? AND user_id = ?"
    );

    $check->execute([$id, $user_id]);

    if (!$check->fetch()) {
        echo json_encode([
            "success" => false,
            "message" => "Produit introuvable ou accès refusé"
        ]);
        exit;
    }

    // Préparer les données à modifier
    $sql = "UPDATE products SET
                title = ?,
                description = ?,
                category = ?,
                condition_product = ?,
                type = ?
            WHERE id = ? AND user_id = ?";

    $params = [
        $title,
        $description,
        $category,
        $condition_product,
        $type,
        $id,
        $user_id
    ];

    // Si une nouvelle image est envoyée
    if (isset($_FILES["image"]) &&
        $_FILES["image"]["error"] != UPLOAD_ERR_NO_FILE) {

        if ($_FILES["image"]["error"] != UPLOAD_ERR_OK) {
            throw new Exception("Erreur pendant l'envoi de l'image");
        }

        if ($_FILES["image"]["size"] > 5 * 1024 * 1024) {
            throw new Exception("Image trop grande (maximum 5 Mo)");
        }

        $extension = strtolower(
            pathinfo($_FILES["image"]["name"], PATHINFO_EXTENSION)
        );

        $extensionsAutorisees = ["jpg", "jpeg", "png", "webp"];

        if (!in_array($extension, $extensionsAutorisees)) {
            throw new Exception("Format image non autorisé");
        }

        $dossier = "uploads/";

        if (!is_dir($dossier)) {
            mkdir($dossier, 0777, true);
        }

        $nomImage = "product_" . uniqid() . "." . $extension;
        $cheminImage = $dossier . $nomImage;

        if (!move_uploaded_file(
            $_FILES["image"]["tmp_name"],
            $cheminImage
        )) {
            throw new Exception("Impossible d'enregistrer l'image");
        }

        // Ajouter la colonne image à la mise à jour
        $sql = "UPDATE products SET
                    title = ?,
                    description = ?,
                    category = ?,
                    condition_product = ?,
                    type = ?,
                    image = ?
                WHERE id = ? AND user_id = ?";

        $params = [
            $title,
            $description,
            $category,
            $condition_product,
            $type,
            $nomImage,
            $id,
            $user_id
        ];
    }

    $stmt = $conn->prepare($sql);
    $stmt->execute($params);

    echo json_encode([
        "success" => true,
        "message" => "Produit modifié avec succès"
    ]);

} catch (Exception $e) {

    echo json_encode([
        "success" => false,
        "message" => $e->getMessage()
    ]);

} catch (PDOException $e) {

    echo json_encode([
        "success" => false,
        "message" => "Erreur base de données"
    ]);
}
?>
