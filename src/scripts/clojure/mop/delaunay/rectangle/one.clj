(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;----------------------------------------------------------------
(ns mop.delaunay.rectangle.one
  {:doc     "Use JavaFX to display a delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-04"}

  (:require
   [mop.delaunay :as md])
  (:import
   [java.util Collection]
   [javafx.scene Group]
   [mop.java.cmplx ZeroSimplex]
   [mop.java.geometry.delaunay Util]
   [mop.java.geometry.euclidean BoundingBoxD2 VectorD2]
   [mop.java.jfx JfxWorld] ))
;;----------------------------------------------------------------
;; call mvn -q -DskipTests=true install && cljfx src\scripts\clojure\mop\delaunay\rectangle\one.clj
;;----------------------------------------------------------------
(defn make-world []
  (let [frame (Util/rectangleFrame (BoundingBoxD2. 0.0 1.0 0.0 1.0))
        builders (map (fn [maker] (maker frame)) md/builder-makers)
        sites {(ZeroSimplex/make "s") (VectorD2. 0.5 0.5)}
        exclude #{}
        children (map #(md/jfx-edges % sites exclude) builders)
        group (Group. ^Collection children)]
    (.setId group "rectangle-one")
    group))
;;----------------------------------------------------------------
(System/setProperty "glass.win.uiScale" "1")
(JfxWorld/setWorldBuilder make-world)
(JfxWorld/launch JfxWorld (make-array String 0))
