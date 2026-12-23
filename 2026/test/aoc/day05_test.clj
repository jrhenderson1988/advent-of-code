(ns aoc.day05-test
  (:require [clojure.test :refer [deftest is]]
            [aoc.day05 :as day05]))

(def sample-input "[9] [*9] [/2] [1->9] [oct] [bksp]")

(deftest part1-test
  (is (= 4268 (day05/part1 sample-input))))

;; (deftest part2-test
;;   (is (= 16 (day05/part2 sample-input2))))