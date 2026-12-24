(ns aoc.util
  (:require [clojure.string :as str]))

(defn read-file [path]
  (str/trim
   (try
     (slurp path)
     (catch Exception _ nil))))

(defn lines [value]
  (map str/trim (str/split-lines (str/trim value))))

(defn grid-points [height width]
  (mapcat (fn [y] (map (fn [x] [y x]) (range width))) (range height)))

(defn to-int [s] (Integer/parseInt s))

(defn fatal [error]
  (do
    (binding [*out* *err*]
      (println error)
      (System/exit 1))))
