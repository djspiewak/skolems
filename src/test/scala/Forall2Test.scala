/*
 * Copyright 2019 Daniel Spiewak
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import skolems.∀∀

object Forall2Test {
  trait Profunctor[=>:[_, _]] {
    def dimap[S,T,A,B](sa: S => A, bt: B => T): A =>: B => S =>: T
  }

  type Optic[P[_, _],S,T,A,B] = P[A,B] => P[S,T]
  type Iso[S,T,A,B] = ∀∀[λ[P[_,_] => Profunctor[P] => Optic[P,S,T,A,B]]]

  def iso[S,T,A,B](sa: S => A, bt: B => T): Iso[S,T,A,B] =
    ∀∀[λ[P[_,_] => Profunctor[P] => Optic[P,S,T,A,B]]](P => pab => P.dimap(sa, bt)(pab))

  implicit val functionProfunctor: Profunctor[Function1] =
    new Profunctor[Function1] {
      def dimap[S,T,A,B](sa: S => A, bt: B => T): (A => B) => S => T =
        pab => sa.andThen(pab).andThen(bt)
    }

}
