(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;----------------------------------------------------------------
(ns mop.delaunay.rectangle.nonconvex
  {:doc     "Use JavaFX to display a delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-04"}

  (:require
   [mop.delaunay :as md])
  (:import
   [java.util Collection]
   [javafx.scene Group]
   [mop.java.geometry.delaunay Util]
   [mop.java.geometry.euclidean VectorD2]
   [mop.java.jfx JfxWorld]))
;;----------------------------------------------------------------
;; call mvn -q -DskipTests=true install && cljfx src\scripts\clojure\mop\delaunay\rectangle\nonconvex.clj
;;----------------------------------------------------------------
(defn make-world []
  (let [sites (Util/siteMap #{(VectorD2. 0.5 0.25)
                              (VectorD2. 0.5 0.75)
                              (VectorD2. 0.25 0.5)
                              (VectorD2. 0.75 0.5)
                              (VectorD2. 0.25 0.2)
                              (VectorD2. 0.75 0.2)})
        frame (Util/rectangleFrame ^Iterable (vals sites))
        builders (map (fn [maker] (maker frame)) md/builder-makers)
        exclude (.vertices (.cmplx frame))
        children (map #(md/jfx-edges % sites exclude) builders)
        group (Group. ^Collection children)]
    (.setId group "rectangle-nonconvex")
    group))
;;----------------------------------------------------------------
(System/setProperty "glass.win.uiScale" "1")
(JfxWorld/setWorldBuilder make-world)
(JfxWorld/launch JfxWorld (make-array String 0))
