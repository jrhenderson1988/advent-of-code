(ns aoc.day08-test
  (:require [clojure.test :refer [deftest is]]
            [aoc.day08 :as day08]))

(def sample-input
  "Seed: abcde
Password start: 60
Password length: 8")

(deftest part1-test
  (is (= "dceacbed" (day08/part1 sample-input))))

;; (deftest part2-test
;;   (is (= "12,22" (day08/part2-target sample-input [11 20] [10 22] [12 20] 7))))