(ns aoc.core
  (:require [aoc.util :as util]))

(defn zero-pad [day]
  (if (< (Integer/parseInt day) 10)
    (str "0" day)
    (str "" day)))

(defn run-part [day part input]
  (let [f (requiring-resolve (symbol (str "aoc.day" (zero-pad day) "/part" part)))]
    (let [result (f input)]
      (println "Part" part ":" result))))

(defn run-day [day input]
  (do
    (println "===" "Day" day "===")
    (run-part day 1 input)
    (run-part day 2 input)))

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

