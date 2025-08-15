data class Article(
    val id: Int,
    val name: String,
    val description: String?,
    val price: Double,
    val images: List<ArticleImage>,
    val created_at: String?,
    val updated_at: String?
)

data class ArticleImage(
    val id: Int,
    val url: String,
    val imageable_id: Int,
    val imageable_type: String,
    val created_at: String?,
    val updated_at: String?
)

data class ApiResponse<T>(
    val data: T?,
    val message: String?,
    val status: String?
)