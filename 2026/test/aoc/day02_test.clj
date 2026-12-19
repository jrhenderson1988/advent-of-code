(ns aoc.day02-test
  (:require [clojure.test :refer [deftest is]]
            [aoc.day02 :as day02]))

(deftest part1-test
  (is (= 16 (day02/part1 "obbvb"))))
;;   (is (= 11 (day02/part1 "roygbv")))
;;   (is (= 30 (day02/part1 "vbgyor")))
;;   (is (= 35 (day02/part1 "vvvvvv"))))

;; (deftest part2-test
;;   (is (= 193050 (day01/part2 sample-input))))

