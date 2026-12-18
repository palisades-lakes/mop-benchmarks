(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;----------------------------------------------------------------
(ns mop.delaunay.rectangle.nonconvex
  {:doc     "Use JavaFX to display a delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-17"}

  (:require
   [mop.delaunay :as md])
  (:import
   [java.util List]
   [mop.java.geometry.delaunay Util]
   [mop.java.geometry.euclidean VectorD2]
   [mop.java.jfx JfxWorld]))
;;----------------------------------------------------------------
;; call mvn -q -DskipTests=true install && cljfx src\scripts\clojure\mop\delaunay\rectangle\nonconvex.clj
;;----------------------------------------------------------------

(defn make-world []
   (let [^List points [(VectorD2. 0.5 0.25)
                       (VectorD2. 0.5 0.75)
                       (VectorD2. 0.25 0.5)
                       (VectorD2. 0.75 0.5)
                       (VectorD2. 0.25 0.2)
                       (VectorD2. 0.75 0.2)]
         frame (Util/rectangleFrame points)]
     (md/make-world "rectangle-nonconvex" points frame)))

;;----------------------------------------------------------------
(System/setProperty "glass.win.uiScale" "1")
(JfxWorld/setWorldBuilder make-world)
(JfxWorld/launch JfxWorld (make-array String 0))
