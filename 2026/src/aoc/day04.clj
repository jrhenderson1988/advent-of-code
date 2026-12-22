(ns aoc.day04
  (:require [aoc.util :as util])
  (:require [clojure.string :as str])
  (:require [clojure.set :as sets]))

(defn nth-char-of-each [partitions n]
  (map (fn [partition] (nth partition n \?)) partitions))

;; Remove wildcards and count unique characters
(defn count-distinct-chars [chars]
  (count (sets/difference (set chars) #{\?})))

;; Check if a prefix/sequence of size "size" matches the full input line.
;; We split the string into equal (or smaller at the end) substrings of the given size and check the
;; same character (by index) in each of the substrings to make sure that they match (or are 
;; wildcards). If they all line up fine and there's no conflicting characters at that every index of
;; the partition size, we return true.
(defn valid-prefix-size? [line size]
  (let [partitions (partition-all size line)]
    (every?
     #(>= 1 %)
     (map #(count-distinct-chars (nth-char-of-each partitions %)) (range 0 size)))))

(defn shortest-sequence [line]
  (first (filter #(valid-prefix-size? line %) (range 1 (+ 1 (count line))))))

(defn join-lines [lines]
  (str/join lines))

(defn part1 [input]
  (reduce + (map #(shortest-sequence %) (util/lines input))))

(defn part2 [input]
  (shortest-sequence (join-lines (util/lines input))))

;;;;;;; APPROACH
;; N = start with 1 and go up to len(size of input)
;; split input into substrings/arrays of size N (equal, pad with ? on the end if needed)
;; arrange each split input on top of each other and compare the characters at each position
;; if all the characters at each position match each other, then we have our answer (N)
;; if there's any that don't match, we continue up to the next N