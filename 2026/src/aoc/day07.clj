(ns aoc.day07
  (:require [aoc.util :as util])
  (:require [clojure.string :as str])
  (:require [clojure.set :as sets]))

(declare resolve-id)

;; at simply returns the coordinates
(defn resolve-at [[x y] instructions] [x y])

;; between resolves a and resolves b and then finds the mid point between them
(defn resolve-between [[a b] instructions]
  (let [[ax ay] (resolve-id a instructions)
        [bx by] (resolve-id b instructions)]
    [(quot (+ ax bx) 2) (quot (+ ay by) 2)]))

;; from offsets the coordinates found by resolving the other
(defn resolve-from [[dx dy other] instructions]
  (let [[x y] (resolve-id other instructions)]
    [(+ dx x) (+ dy y)]))

(defn resolve-id [id instructions]
  (let [instruction (get instructions id)
        [type & args] instruction]
    (case type
      :between (resolve-between (vec args) instructions)
      :at (resolve-at (vec args) instructions)
      :from (resolve-from (vec args) instructions)
      nil)))

(defn parse-at [rest]
  (let [[_ x y] (vec (re-matches #"at (\d+),(\d+)" rest))]
    [:at (util/to-int x) (util/to-int y)]))

(defn parse-between [rest]
  (let [[_ a b] (vec (re-matches #"between ([A-Za-z]+) and ([A-Za-z]+)" rest))]
    [:between a b]))

(defn parse-from [rest]
  (let [[_ x y o] (vec (re-matches #"([+-]?\d+),([+-]?\d+) from ([A-Za-z]+)" rest))]
    [:from (util/to-int x) (util/to-int y) o]))

(defn parse-line [line]
  (let [parts (str/split line #" is ")
        [id rest] parts
        rule (cond
               (str/starts-with? rest "at") (parse-at rest)
               (str/starts-with? rest "between") (parse-between rest)
               (or (str/starts-with? rest "+") (str/starts-with? rest "-")) (parse-from rest)
               :else nil)]
    [id rule]))

(defn parse-input [input]
  (map parse-line (util/lines input)))

(defn part1 [input]
  (let [instructions (parse-input input)
        instruction-map (into {} instructions)
        [x y] (resolve-id "SHOVEL" instruction-map)]
    (str x "," y)))

(defn add-known-keys [values instruction]
  (let [[id rest] instruction
        [type & args] rest]
    (case type
      :at (assoc values id [:missing])
      :from (assoc (assoc values id [:missing]) (last args) [:missing])
      :between (assoc (assoc (assoc values id [:missing]) (first args) [:missing]) (last args) [:missing])
      nil)))

(defn missing? [value]
  (or (= :missing (first value)) (= :missing-dependency (first value))))

(defn known? [value]
  (and (number? (first value)) (number? (last value))))

(defn total-known-coords [coords]
  (count (filter known? (vals coords))))

(defn apply-instruction [coords instruction]
  (let [[id instruction] instruction
        [type & args] instruction]
    (if (known? (get coords id)) ;; if we already know the ID, skip applying the instruction
      coords
      (case type
        :at (let [[x y] args]
              (assoc coords id [x y]))
        :from (let [[dx dy other] args
                    other-coords (get coords other)]
                (if (known? other-coords)
                  (let [[x y] other-coords]
                    (assoc coords id [(+ x dx) (+ y dy)]))
                  (assoc coords id [:missing-dependency other])))
        :between (let [[a b] args
                       a-coords (get coords a)
                       b-coords (get coords b)]
                   (if (and (known? a-coords) (known? b-coords))
                     (let [[ax ay] a-coords
                           [bx by] b-coords]
                       (assoc coords id [(quot (+ ax bx) 2) (quot (+ ay by) 2)]))
                     (assoc coords id [:missing-dependency
                                       (if (known? a-coords) a-coords a)
                                       (if (known? b-coords) b-coords b)])))

        coords))))

(defn resolve-known-coords [instructions coords]
  (loop [coords coords]
    (let [new-coords (reduce apply-instruction coords instructions)
          new-total-known (total-known-coords new-coords)
          total-known (total-known-coords coords)]
      ;; (println new-total-known "vs" total-known)
      (if (= (total-known-coords coords) (total-known-coords new-coords))
        new-coords
        (recur new-coords)))))

(defn candidate-for-between-inference? [between coords]
  (let [[id rule] between
        [_ a b] rule
        id-known? (known? (get coords id))
        a-known? (known? (get coords a))
        b-known? (known? (get coords b))
        known-args-count (+ (if a-known? 1 0) (if b-known? 1 0))
        candidate? (and id-known? (= 1 known-args-count))]
    ;; (if candidate? (println id "(" id-known? ") ->" a "(" a-known? ") /" b "(" b-known? ")"))
    candidate?))

(defn infer-between-instruction [instruction coords]
  (let [[id instruction] instruction
        [_ a b] instruction
        id-value (get coords id)
        a-value (get coords a)
        b-value (get coords b)]
    (if (known? a-value)
      (let [[ax ay] a-value
            [idx idy] id-value
            bx (- (* 2 idx) ax)
            by (- (* 2 idy) ay)]
        ;; (println "id=" id-value ", a=" a-value ", b=" b-value "inferred =" [bx by])
        (assoc coords b [bx by]))
      (let [[bx by] b-value
            [idx idy] id-value
            ax (- (* 2 idx) bx)
            ay (- (* 2 idy) by)]
        ;; (println "id=" id-value ", a=" a-value ", b=" b-value "inferred =" [ax ay])
        (assoc coords a [ax ay])))))

(defn infer-unknown-betweens [instructions coords]
  ;; any "between" instructions where one of the dependencies is missing but the target is known ->
  ;;   we can infer the missing value. Example:
  ;;     A is between B and C
  ;;     if we know A is [4, 4] and we know that C is [8, 8], A must be bang in the middle of B and C
  ;;     so B must be [0, 0]. Because ([0, 0] + [8, 8]) / 2 is [4, 4]
  ;;
  ;;     A = ((B + C) / 2)
  ;;     A * 2 = (B + C)
  ;;     (A * 2) - C = B
  ;;     
  ;;     putting it back into this equation:
  ;;     B = ([4, 4] * 2) - [8, 8] = [0, 0]
  ;;
  ;; ????? Could we also infer FROM? If we have A is X,Y from B and we know A but not B, we could
  ;; theoretically do the opposite movement to get B?

  (let [betweens (filter (fn [[id instruction]] (= :between (first instruction))) instructions)
        candidates (filter (fn [between] (candidate-for-between-inference? between coords)) betweens)]
    (println "- between candidates:" (count candidates))
    (reduce (fn [acc instruction] (infer-between-instruction instruction acc)) coords candidates)
    ;; (println betweens)
    )

  ;; iterate through the "between" instructions
  ;; check if we have a value for the target and a value for one of the dependencies... if we do, we
  ;;  can find the value for the missing dependency
  ;;
  ;; once we've done this, we can try to resolve more coordinates since we may have filled in some 
  ;; more dependencies of other instructions and then we can repeat our inference of unknowns 
  ;; because the second pass of resolving may have provided us one dependency of another rule
  )

(defn infer-from-instruction [instruction coords]
  ;; ID = OTHER + A -> OTHER = ID - A
  (let [[id rule] instruction
        [_ dx dy other] rule
        id-coords (get coords id)
        [idx idy] id-coords
        ox (- idx dx)
        oy (- idy dy)
        updated (assoc coords other [ox oy])]
    ;; (println "-" other "(" [ox oy] ")" "=" id "(" id-coords ") -" [dx dy])
    updated))

(defn candidate-for-from-inference? [instruction coords]
  (let [[id rule] instruction
        [_ _ _ other] rule
        id-value (get coords id)
        id-known? (known? id-value)
        other-value (get coords other)
        other-known? (known? other-value)
        candidate? (and id-known? (not other-known?))]
    ;; (if candidate? (println "- CANDIDATE" id "(" id-value ") ->" other "(" other-value ")"))
    candidate?))

(defn infer-unknown-froms [instructions coords]
  (let [froms (filter (fn [[id instruction]] (= :from (first instruction))) instructions)
        candidates (filter (fn [from] (candidate-for-from-inference? from coords)) froms)]
    (println "- from candidates:" (count candidates))
    (let [inferred (reduce (fn [acc instruction] (infer-from-instruction instruction acc)) coords candidates)]
      (println "-" (total-known-coords coords) "to" (total-known-coords inferred))
      inferred)))

(defn resolve-and-infer [instructions coords]
  (let [resolved (resolve-known-coords instructions coords)
        inferred (infer-unknown-betweens instructions resolved)
        inferred (infer-unknown-froms instructions inferred)

        inferred (resolve-known-coords instructions inferred)
        inferred (infer-unknown-betweens instructions inferred)
        inferred (infer-unknown-froms instructions inferred)

        inferred (resolve-known-coords instructions inferred)
        inferred (infer-unknown-betweens instructions inferred)
        inferred (infer-unknown-froms instructions inferred)

        inferred (resolve-known-coords instructions inferred)
        inferred (infer-unknown-betweens instructions inferred)
        inferred (infer-unknown-froms instructions inferred)

        inferred (resolve-known-coords instructions inferred)
        inferred (infer-unknown-betweens instructions inferred)
        inferred (infer-unknown-froms instructions inferred)

        inferred (resolve-known-coords instructions inferred)
        inferred (infer-unknown-betweens instructions inferred)
        inferred (infer-unknown-froms instructions inferred)]

    ;; (println (get inferred "PWVTCH"))
    ;; (println (get inferred "TR"))
    ;; (println (get inferred "MTCHB"))

;; TODO - repeat this until we've found X

    (println "- before:" (total-known-coords resolved) ", after:" (total-known-coords inferred))

    inferred))

;; Looks to be some form of maths voodoo going on. X isn't a value defined in the input
;; as having instructions on how to find it, but it does appear in the input as an 
;; argument. To find X we're probably going to have to find out other values and look to
;; sub them in and infer it. Starting to feel like some sort of algebra or SAT solving 
;; is needed here. Too much maths for me for now.
(defn part2 [input]
  (let [instructions (parse-input input)
        coords (reduce add-known-keys {} instructions)
        coords (resolve-and-infer instructions coords)]
    ;; (doseq [[k v] coords] (println k "=" v))
    ;; (println (total-known-coords coords))
    ;; (println (- (total-known-coords coords) (count coords)))
    nil))