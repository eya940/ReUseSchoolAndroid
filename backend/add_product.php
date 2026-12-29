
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

$user_id = $_POST["user_id"] ?? "";
$title = trim($_POST["title"] ?? "");
$description = trim($_POST["description"] ?? "");
$category = trim($_POST["category"] ?? "");
$condition_product = trim($_POST["condition_product"] ?? "");
$type = strtolower(trim($_POST["type"] ?? ""));

// Vérification des champs
if (
    $user_id == "" ||
    $title == "" ||
    $category == "" ||
    !in_array($type, ["don", "echange"])
) {
    echo json_encode([
        "success" => false,
        "message" => "Veuillez remplir les champs obligatoires"
    ]);
    exit;
}

try {

    // Vérifier si l'utilisateur existe
    $check = $conn->prepare("SELECT id FROM users WHERE id = ?");
    $check->execute([$user_id]);

    if (!$check->fetch()) {
        echo json_encode([
            "success" => false,
            "message" => "Utilisateur introuvable"
        ]);
        exit;
    }

    // Gestion de l'image
    $imageName = null;

    if (
        isset($_FILES["image"]) &&
        $_FILES["image"]["error"] == UPLOAD_ERR_OK
    ) {

        $allowed = ["jpg", "jpeg", "png", "webp"];

        $extension = strtolower(
            pathinfo($_FILES["image"]["name"], PATHINFO_EXTENSION)
        );

        if (!in_array($extension, $allowed)) {
            echo json_encode([
                "success" => false,
                "message" => "Format image non autorisé"
            ]);
            exit;
        }

        if ($_FILES["image"]["size"] > 5 * 1024 * 1024) {
            echo json_encode([
                "success" => false,
                "message" => "Image trop volumineuse"
            ]);
            exit;
        }

        if (!is_dir("uploads")) {
            mkdir("uploads", 0755, true);
        }

        $imageName = uniqid("product_", true) . "." . $extension;

        if (!move_uploaded_file(
            $_FILES["image"]["tmp_name"],
            "uploads/" . $imageName
        )) {
            echo json_encode([
                "success" => false,
                "message" => "Erreur lors de l'envoi de l'image"
            ]);
            exit;
        }
    }

    // Ajouter le produit
    $sql = "INSERT INTO products
            (user_id, title, description, category,
             condition_product, type, image)
            VALUES (?, ?, ?, ?, ?, ?, ?)";

    $stmt = $conn->prepare($sql);

    $stmt->execute([
        $user_id,
        $title,
        $description,
        $category,
        $condition_product,
        $type,
        $imageName
    ]);

    echo json_encode([
        "success" => true,
        "message" => "Produit ajouté avec succès"
    ]);

} catch (PDOException $e) {

    // Afficher l'erreur réelle pour le test
    echo json_encode([
        "success" => false,
        "message" => $e->getMessage()
    ]);
}
?>
