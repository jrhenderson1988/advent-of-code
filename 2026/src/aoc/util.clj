(ns aoc.util)

(defn read-file [path]
  (try
    (slurp path)
    (catch Exception _ nil)))

(defn fatal [error]
  (do
    (binding [*out* *err*]
      (println error)
      (System/exit 1))))