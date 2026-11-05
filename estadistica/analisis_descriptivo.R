# Análisis descriptivo para los datasets del proyecto AetherNet.
# Trazabilidad: Sprint 4, EST-06; RNF-2.2 y HU-03.

find_project_root <- function() {
  args <- commandArgs(trailingOnly = FALSE)
  file_arg <- grep("^--file=", args, value = TRUE)
  if (length(file_arg) > 0) {
    script_path <- normalizePath(sub("^--file=", "", file_arg[[1]]),
                                 mustWork = FALSE)
    candidate <- dirname(dirname(script_path))
    if (dir.exists(file.path(candidate, "stats", "Dataset"))) return(candidate)
  }

  current <- normalizePath(getwd(), mustWork = FALSE)
  for (candidate in c(current, dirname(current))) {
    if (dir.exists(file.path(candidate, "stats", "Dataset"))) return(candidate)
  }
  stop("No encuentro stats/Dataset. Abre el proyecto desde la raíz del repositorio.")
}

project_root <- find_project_root()
dataset_dir <- file.path(project_root, "stats", "Dataset")
project_data_dir <- file.path(project_root, "stats", "data")
output_dir <- file.path(project_root, "estadistica", "resultados")
dir.create(output_dir, recursive = TRUE, showWarnings = FALSE)

dataset_sources <- list(
  list(path = file.path(dataset_dir, "water-level_turbidity-high.csv"),
       name = "water-level_turbidity-high"),
  list(path = file.path(dataset_dir, "water-level_turbidity-medium.csv"),
       name = "water-level_turbidity-medium"),
  list(path = file.path(dataset_dir, "water-level_turbidity-low.csv"),
       name = "water-level_turbidity-low"),
  list(path = file.path(dataset_dir, "gesture_dataset.csv"),
       name = "gesture_dataset"),
  list(path = file.path(project_data_dir, "ema-real-531.csv"),
       name = "ema-real-531")
)

missing_files <- vapply(
  dataset_sources,
  function(source) if (!file.exists(source$path)) source$path else NA_character_,
  character(1)
)
missing_files <- missing_files[!is.na(missing_files)]
if (length(missing_files) > 0) {
  stop("No se encontraron estos archivos: ", paste(missing_files, collapse = ", "))
}

# Los identificadores y marcas de tiempo no son mediciones del sensor.
identifier_columns <- c("id", "frame_id", "timestamp_ms", "time_s", "sujeto_id", "valido")
percentile_probs <- c(0.01, 0.05, 0.10, 0.25, 0.50, 0.75, 0.90, 0.95, 0.99)

calculate_mode <- function(x) {
  x <- x[is.finite(x)]
  if (length(x) == 0) return(NA_character_)
  frequencies <- table(x)
  highest_frequency <- max(frequencies)
  # Si no hay repetición, la variable no tiene una moda observada.
  if (highest_frequency == 1) return(NA_character_)
  modes <- names(frequencies)[frequencies == highest_frequency]
  paste(modes, collapse = "; ")
}

summarize_variable <- function(x, dataset, variable) {
  x <- x[is.finite(x)]
  n <- length(x)
  if (n == 0) return(NULL)
  average <- mean(x)
  std_dev <- if (n > 1) sd(x) else NA_real_
  variance <- if (n > 1) var(x) else NA_real_
  cv <- if (is.finite(std_dev) && average != 0) 100 * std_dev / abs(average) else NA_real_

  data.frame(
    dataset = dataset,
    variable = variable,
    n = n,
    media = average,
    moda = calculate_mode(x),
    mediana = median(x),
    minimo = min(x),
    maximo = max(x),
    # Convención de clase: el rango es el punto medio de los dos extremos.
    rango = (min(x) + max(x)) / 2,
    # Recorrido total observado (máximo - mínimo). El rango de clase no lo mide,
    # así que se conserva en su propia columna.
    amplitud = diff(range(x)),
    varianza_muestral = variance,
    desviacion_estandar_muestral = std_dev,
    coeficiente_variacion_pct = cv,
    stringsAsFactors = FALSE
  )
}

summary_rows <- list()
quantile_rows <- list()

for (source in dataset_sources) {
  data <- read.csv(source$path, check.names = FALSE)

  # Para gestos, los estadísticos usan únicamente observaciones marcadas válidas.
  if ("valido" %in% names(data)) data <- data[data$valido == 1, , drop = FALSE]

  numeric_columns <- names(data)[vapply(data, is.numeric, logical(1))]
  measured_columns <- setdiff(numeric_columns, identifier_columns)
  if (length(measured_columns) == 0) next

  dataset_name <- source$name
  for (column in measured_columns) {
    values <- data[[column]]
    summary_rows[[length(summary_rows) + 1]] <- summarize_variable(
      values, dataset_name, column
    )

    finite_values <- values[is.finite(values)]
    if (length(finite_values) > 0) {
      quantiles <- quantile(finite_values, probs = percentile_probs,
                            names = FALSE, type = 7)
      quantile_rows[[length(quantile_rows) + 1]] <- data.frame(
        dataset = dataset_name,
        variable = column,
        percentil = percentile_probs * 100,
        cuantil = quantiles,
        stringsAsFactors = FALSE
      )
    }
  }
}

summary_table <- do.call(rbind, summary_rows)
quantile_table <- do.call(rbind, quantile_rows)
write.csv(summary_table, file.path(output_dir, "resumen_estadistico.csv"),
          row.names = FALSE, na = "")
write.csv(quantile_table, file.path(output_dir, "percentiles_cuantiles.csv"),
          row.names = FALSE, na = "")

cat("Análisis completado.\n")
cat("Datasets procesados:", length(dataset_sources), "\n")
cat("Variables numéricas analizadas:", nrow(summary_table), "\n")
cat("Resultados:", output_dir, "\n")
