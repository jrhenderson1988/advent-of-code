(ns aoc.core
  (:require [aoc.util :as util]))

(defn zero-pad [day]
  (if (< (Integer/parseInt day) 10)
    (str "0" day)
    (str "" day)))

(defn run-day [day input]
  (let [f (requiring-resolve (symbol (str "aoc.day" (zero-pad day) "/run")))]
    (f input)))

(defn run [day]
  (let
   [filename (str "inputs/" (zero-pad day) ".txt")
    content (util/read-file filename)]
    (if (not= nil content)
      (run-day day content)
      (util/fatal (str "Error: file not found: " filename)))))

(defn -main [& args]
  (if (not= 1 (count args))
    (util/fatal "Error: expected exactly 1 argument")
    (run (first args))))

