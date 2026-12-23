(ns aoc.day05
  (:require [aoc.util :as util])
  (:require [clojure.string :as str])
  (:require [clojure.set :as sets]))

(defn two-button-combinations [buttons]
  (for [x buttons
        y buttons]
    [x, y]))

(defn three-button-combinations [buttons]
  (for [x buttons
        y buttons
        z buttons]
    [x, y, z]))

(defn combinations [buttons]
  (into []
        (concat
         [[]]
         (map (fn [btn] [btn]) buttons)
         (two-button-combinations buttons)
         (three-button-combinations buttons))))

(defn to-int [s] (Integer/parseInt s))

(defn to-str [i] (str i))

(defn apply-button [current button]
  (let [op (first button)]
    (case op
      :backspace (quot current 10) ;; integer division by 10 removes last number
      :octal (to-int (Long/toOctalString current))
      :append (to-int (str (str current) (str (last button))))
      :multiply (* current (last button))
      :divide (quot current (last button))
      :replace (to-int (str/replace (str current) (str (nth button 1)) (str (nth button 2)))))))

(defn apply-button-with-limit [current button]
  (let [result (apply-button current button)]
    (if (> result 9999)
      current
      result)))

(defn apply-all-buttons-with-limit [values buttons]
  (apply sets/union
         (set
          (map
           (fn [val]
             (set
              (map
               (fn [btn] (apply-button-with-limit val btn))
               buttons)))
           values))))

(defn calculate-result [buttons]
  (do
    ;; (print buttons "->"))
    (let [result (reduce (fn [acc btn] (apply-button acc btn)) 0 buttons)]
    ;; (println result)
      result)))

(defn parse-unary-op [s prefix]
  (to-int (str/replace s prefix "")))

(defn parse-binary-op [s operator]
  (str/split s (re-pattern (java.util.regex.Pattern/quote operator))))

(defn parse-instruction [button]
  (cond
    (= "bksp" button) [:backspace]
    (= "oct" button) [:octal]
    (str/starts-with? button "*") [:multiply (parse-unary-op button "*")]
    (str/starts-with? button "/") [:divide (parse-unary-op button "/")]
    (str/includes? button "->") (into [:replace] (parse-binary-op button "->"))
    :else [:append (to-int button)]))

(defn parse-buttons [input]
  (map #(parse-instruction (last %)) (re-seq #"\[(.*?)\]" input)))

(defn part1 [input]
  (let [buttons (parse-buttons input)
        combinations (combinations buttons)]
    (reduce + (set (map (fn [combo] (calculate-result combo)) combinations)))))

(defn part2 [input]
  (let [buttons (parse-buttons input)]
    (reduce
     +
     (loop [items #{0}]
       (let [updated (apply-all-buttons-with-limit items buttons)]
         (if (= (count items) (count updated))
           updated
           (recur updated)))))))

;; possible approach
;; - maintain a set of possible numbers & start with 0 in the set
;; - apply each button to every number in the set and add the results to the set
;; - if the set changes (gets bigger) we do the same again
;; - we keep going until the set stays the same for every button