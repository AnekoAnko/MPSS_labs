package com.example.lab7_autorotatemanager.domain.model

/** Classes predicted by the model. Order matches the model output and activity_labels.txt. */
enum class ActivityClass(val label: String, val english: String) {
    STILL("Спокій", "Still"),
    WALKING("Ходьба", "Walking"),
    RUNNING("Біг", "Running"),
    ANOMALY("Аномалія", "Anomaly");

    companion object {
        fun fromIndex(index: Int): ActivityClass = entries[index]
    }
}

/** Result of one inference: class probabilities and metadata. */
data class Prediction(
    /** Softmax probabilities (sum ≈ 1), indexed by ActivityClass.ordinal. */
    val probabilities: FloatArray,
    /** Duration of interpreter.run(), ms. */
    val inferenceMs: Float,
    /** Window timestamp, epoch ms. */
    val timestamp: Long
) {
    val best: ActivityClass get() = ActivityClass.fromIndex(probabilities.indices.maxByOrNull { probabilities[it] } ?: 0)
    val confidence: Float get() = probabilities.maxOrNull() ?: 0f

    /** e.g. "Walking (92%)". */
    fun format(): String = "${best.english} (${"%.0f".format(confidence * 100)}%)"

    override fun equals(other: Any?): Boolean =
        other is Prediction && probabilities.contentEquals(other.probabilities) &&
            inferenceMs == other.inferenceMs && timestamp == other.timestamp

    override fun hashCode(): Int = probabilities.contentHashCode() * 31 + timestamp.hashCode()
}

/** Model description for the UI: input/output tensors. */
data class ModelInfo(
    val fileName: String,
    val sizeBytes: Long,
    val inputShape: List<Int>,
    val inputType: String,
    val outputShape: List<Int>,
    val outputType: String,
    val labels: List<String>
) {
    fun describe(): String =
        "in ${inputShape} $inputType → out ${outputShape} $outputType"
}
