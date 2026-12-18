(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;----------------------------------------------------------------
(ns mop.delaunay.hexagon.uniform
  {:doc     "Use JavaFX to display a delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-17"}

  (:require
   [mop.delaunay :as md])
  (:import
   [java.util List]
   [mop.java.geometry Generators]
   [mop.java.geometry.delaunay Util]
   [mop.java.jfx JfxWorld]
   [mop.java.numbers Doubles]
   [mop.java.prng PRNG]))
;;----------------------------------------------------------------
;; call mvn -q -DskipTests=true install && cljfx src\scripts\clojure\mop\delaunay\hexagon\uniform.clj
;;----------------------------------------------------------------

(defn make-world []
  (let [pointGenerator (Generators/vectorD2Generator
                         (Doubles/uniformGenerator
                           (PRNG/well44497b "seeds/Well44497b-2019-01-11.txt")
                           0.0 1.0))
        nsites (* 64 #_1024)
        ^List points (repeatedly nsites #(.next pointGenerator))
        frame (Util/hexagonFrame points)]
    (md/make-world "hexagon-uniform" points frame)))

; ;;----------------------------------------------------------------
  (System/setProperty "glass.win.uiScale" "1")
  (JfxWorld/setWorldBuilder make-world)
  (JfxWorld/launch JfxWorld (make-array String 0))
