/*
 * Copyright 2019-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language
 * governing permissions and limitations under the License.
 */
package org.docksidestage.bizfw.basic.buyticket;

import java.time.Clock;
import java.time.LocalTime;
import java.util.Objects;

// #1on1: 時間が空いても、続きの作業をスムーズにできるようにするのもトレーニング (2026/10/19)
// done kojima javadoc, author追加お願いします by jflute (2026/11/24)
// #1on1: 一応、日本語だけでもOKっちゃOKです (2026/12/09)
// $MavenでJavaDocでHTMLを作ってみた
/**
 * Represents a park ticket with displayed price, available counts to use, entry restrictions, and a type of it. <br>
 * 入園用チケットを表していて、表示価格、有効な入場回数、入場条件、チケットの種類を持ちます。
 *
 * @author jflute
 * @author kojima
 */
public class Ticket {

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    // done kojima nightOnlyは、状態じゃなくて固定データ、finalを付けてもいいかなと by jflute (2026/11/05)
    // インスタンス変数には大きく、固定データ(マスター)と状態データがある。
    private final int displayPrice; // written on ticket, park guest can watch this
    private boolean alreadyIn; // true means this ticket is unavailable
    private int availableCount; // 追加
    private final Clock clock; //すごく「信用できる」おき時計みたいなもの？
    // #1on1: ↑おもしろい！ (2026/12/23)

// 以前の実装のおもいで:
//    private final boolean nightOnly; // 追加
    
    // #1on1: alreadyInの互換性Good。コメントしっかり読んでニュアンスを正しく解釈できてる。 (2026/12/23)
    // 一方で、availableCount == 0 で代用できるので、alreadyIn自体は削除しちゃってもOKなものではある。
    // (isAlreadyIn() の中身を availableCount == 0 にするとか)

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    // done kojima OneDayのとき、availableCountが最後-1で終わるのが不統一 by jflute (2026/10/19)
    // そもそも availableCount の初期値が OneDay だと 0 になるのがズレの原因。
    // $TwoDayがこれを使ってるのを知らないで書いてたかも...
    // BuyResultクラスのgetterの中でnewしてしまっているから、そこがわかりにくくなってる。
    // あまりResultのような入れ物クラスの中でオブジェクトを作り出すってのはやらないので、
    // 素直にBuyResultクラスを使う時も、Ticketのnewは、TicketBoothの中で良いかなと。
//    public Ticket(int displayPrice) { // for OneDay, TwoDay
//        this.displayPrice = displayPrice;
//    }
    // コンストラクタをオーバーロード(小声)...
    // 引数の型や数が違うと使える...?
    // 戻り値の型を変えただけではできない..?
//    public Ticket(int displayPrice, int availableCount) { // for FourDay
//        this.displayPrice = displayPrice;
//        this.availableCount = availableCount;
//    }
    // #1on1: メンターのコメント... (2026/11/24)
    // の通り、引数を変えるとコンストラクターやメソッドは同じ名前で定義できる。
    // つまり、メソッドの識別子って、メソッド名だけじゃなくて引数も入れて識別子。
    // オーバーロードできた方が便利な場面が時々あるのでそういう文法が用意されている。
    // e.g.
    //  System.out.println("a");
    //  System.out.println(1);
    // ただ、"コードを余計に複雑にする恐れがあるので基本は使いたくない手法の一つ"
    // というのは(世の中一般)その通り。
    // オーバーロードは引数の形だけで違いを表現することになっちゃうので...
    // メソッドの業務的な違いの意味が伝わりにくくなる。
    // printlnみたいな業務的な違いが発生しない事務的なオーバーロードだったらいいけど、
    // 今回みたいにFourDay用のコンストラクターとか、Night用のコンストラクターとか、
    // 業務的な用途の違いをオーバーロードで表現すると、名前で表現できないからわかりにくい。
    // " // for FourDay" みたいなコメントで補完するってことは、わかりにくいってこと。
    // なので避けられるなら避けたいところ。(絶対避けなきゃいけないわけじゃないけど)
    // jfluteも、使ってるところはちょこちょこあるけど...
    // 避けられるなら避けるみたいな感じで。
    // (小声: staticのFactoryメソッドなどで隠蔽するとかそういう小テクニックはあるが)
    // なので、今回はすでに一つコンストラクターに集約されているので、それで良いと思う。
    //
    // $Factoryメソッド聞いたことある
    // createBuyResult()がFactoryメソッドに近いというかそう言ってもいい。
    // インスタンスを生成することが目的にメソッド。
    //
    // $試行錯誤の傷跡としては良いのかな
    // そのとおり！試行錯誤で色々な道を辿ることでプロセスごと理解していくことになるのでGood。
    
    // ↓↓↓↓↓こっちにまとめる↓↓↓↓↓
//    public enum TicketType {
//       ONE_DAY, TWO_DAY, FOUR_DAY, NIGHT_ONLY_TWO_DAY
//    }
    // TODO kojima TicketTypeのtype変数だけインスタンス変数定義群から離れているので統合しましょう by jflute (2026/12/23)
    private final TicketType type;

    /**
     * Create a park ticket with the specified property.
     *
     * @param displayPrice The price of ticket to purchase.
     * @param type the type of ticket to issue.
     */
//    public Ticket(int displayPrice, int availableCount, boolean nightOnly, TicketType type) {
//        if (availableCount <= 0) {
//            throw new IllegalArgumentException("availableCount must be greater than zero: " + availableCount);
//        }
//        this.displayPrice = displayPrice;
//        this.availableCount = availableCount;
//        this.nightOnly = nightOnly;
//        this.type = type;
//    }
    public Ticket(int displayPrice, TicketType type) {
        this(displayPrice,type, Clock.systemDefaultZone());
    }

    Ticket(int displayPrice, TicketType type, Clock clock) {
        if (type == null)
            throw new NullPointerException("type");
        this.type = type;
        if (clock == null)
            throw new NullPointerException("clock");
        this.clock = clock;
        this.availableCount = type.getAvailableCount();
        this.displayPrice = displayPrice;
    }


    // ===================================================================================
    //                                                                             In Park
    //                                                                             =======
//    public void doInPark() {
//        if (alreadyIn) {
//            throw new IllegalStateException("Already in park by this ticket: displayedPrice=" + displayPrice);
//        }
//        if (availableCount <= 1){
//            alreadyIn = true;
//        }
//        availableCount --;
//    }
//
//    // done kojima 修行++: isNightを引数で受け取らず、現在夜かどうかはメソッド内で解決しましょう by jflute (2026/11/05)
//    // isNightはisNightNowというニュアンス、現在夜かどうか？という判定。
//    // これは、呼び出し側がつど指定する必要性が本来ないはず。
//    // 現在夜かどうか？は使う人によって変わるものじゃない。
//    // し、使う人が細工していいものではない。
//    // って考えると、現在夜かどうか？は doInPark() の中で閉じて解決したいところ。
//    // だけど、そうすると UnitTest で確認がしづらくなりますので、そこをどうにか。
//    // (UnitTest の実行時間によらず、夜呼び出しと昼呼び出しの動作確認をできるようにしたい)
//
//    // done kojima どうせNightのときにしか使わないメソッド by jflute (2026/11/05)
//    // Nightチケットで夜だったら入れて、昼だったら入れないを表現するメソッド。
//    // doInParkNightOnly(isNight) という感じで夜チケット専用のメソッドって明示したほうがわかりやすいかも。
//    public void doInParkNightOnly(boolean isNight) {
//        // done kojima  || availableCount <= 0 は現状 "念のため" チェックになっている by jflute (2026/11/05)
//        // 入れてもいいけどなくてもいい。doInPark()とdoInPark(isNight)で統一しましょう。
//        // availableCountの判定を残すなら、コメントで「availableCountの判定は念のため」って欲しい。
//        if (alreadyIn) {
//            throw new IllegalStateException("Already in park by this ticket: displayedPrice=" + displayPrice);
//        }
//        if (nightOnly && !isNight) {
//            throw new IllegalStateException("This ticket can only be used at night");
//        }
//        // done kojima doInPark()と結果は同じだけど処理の仕方が違うの不統一なので統一しましょう by jflute (2026/11/05)
//        // done kojima まだ判定のロジックが統一できていない by jflute (2026/11/24)
//        if (availableCount <= 1){
//            alreadyIn = true;
//        }
//        availableCount --;
//    }

    // done kojima 以下の改良版を本線にしちゃってもOKです by jflute (2026/11/24)
    // (上をコメントアウトして思い出に残して、以下を有効にする)
    // (改良版、メソッドで再利用されていて非常にわかりすいコードになってるし)
    // ===================以下もっと改良==========================

    // #1on1: $Uses形式で始めるのは？ (2026/12/23)
    // 慣習として色々な書き方があるので何が正解とか何が悪いとかがあるわけじゃない。
    // 自分の中で統一感があればOK。
    // night-onlyのときの案内が書かれているのとてもGood。
    /**
     * Uses this ticket for one-times park visit and consume one-times park visit.
     * This method doesn't check whether the ticket has night-only restriction.
     * Use {@link #doInParkNightOnly(boolean)} for night-only ticket.
     *
     * @throws IllegalStateException if no available count number for visits remain.
     */
    public void doInPark() {
        checkEnableEnter();
        consumeOnVisit();
    }

    // TODO kojima 上が Uses this ticket 始まりだけど、こっちは Checks 始まりなので... by jflute (2026/12/23)
    // 一瞬、全然違うことするのかな？と思ってしまう。
    // 何かしら、doInPark()に追加しての文章であること、もしくは、最初の概要は同じにするなど工夫は欲しい。
    // #1on1: throwsの例外内訳、orも悪くないけど2行のthrowsでもOKかも。 (2026/12/23)
    // もっとしっかり区別したいのであれば、そもそも例外クラスを作って区別することにはなる。
    // (実務だと、このケースは業務例外なので、独自の例外クラスでやりたいかも)
    // TODO kojima もう isNight 使ってない by jflute (2026/12/23)
    /**
     * Checks night-only restriction and consume one permitted visit.
     *
     * @param isNight {@code true} if it is currently nighttime.
     * @throws IllegalStateException if no available count number for visits remain or if a night-only ticket used during in the day.
     */
    public void doInParkNightOnly(boolean isNight) {
        checkEnableEnter();
//        if (type.isNightOnly() && !isNight) {
        if (type.isNightOnly() && !isNightTime()) {
            throw new IllegalStateException("This ticket can only be used at night");
        }
        consumeOnVisit();
    }

    private boolean isNightTime() {
        // TODO kojima 修行++: night系のチケット種別が増えた時... by jflute (2026/12/23)
        // nightの時間帯がそれぞれ違うってなっても対応できるように。
        // (「18時」の定義が、night系のチケット種別ごとに違うことを想定)
        // (17時始まりのnightチケット、18時始まりのnightチケットがあってもいいように)
        LocalTime now = LocalTime.now(clock);

        // TODO kojima ちょこっと書き方を工夫したいところ...改行の入れ方だけでも。 by jflute (2026/12/23)
        // もしくは、内部判定だけで変数にしたりメソッドにしたり...何かしら直感性が欲しいところ。
        return !(now.isAfter(LocalTime.of(4,0))
                &&
                now.isBefore(LocalTime.of(18,0)));
    }

    /**
     * Checks whether this ticket can be used for another park visit.
     *
     * @throws IllegalStateException if this ticket has been used up.
     */
    private void checkEnableEnter() {
        if (alreadyIn || availableCount <= 0) {
            throw new IllegalStateException("Already in park by this ticket: price= " + displayPrice);
        }
    }

    /**
     * Consumes one permitted visit and sets this ticket as used up when no available count for visits remain.
     */
    private void consumeOnVisit() {
        availableCount --;
        if (availableCount == 0) {
            alreadyIn = true;
        }
    }

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    // #1on1: getterのjavadocジレンマ、概要欄と@returnはほぼ同じになる (2026/12/23)
    // jfluteは、getterは書くことが同じになるなら、@returnのみ書くとかよくやる。
    // 概要欄は必須ではないという感覚。@paramとか@returnの方が重要度高いという感覚。
    // e.g.
    //  /**
    //   * @return the price displayed on the ticket.
    //   */
    // 冗長してるところがあると、人間読まなくなっちゃうので、ノイズを減らすために。
    // まあここは、そういう考え方もあるよくらいなところで。
    /**
     * Returns the price displayed on the ticket.
     *
     * @return the displayed price
     */
    public int getDisplayPrice() {
        return displayPrice;
    }
    /**
     * Returns the type of this ticket.
     *
     * @return the ticket type
     */
    public TicketType getTicketType() {
        return type;
    }

    // #1on1: いいね、alreadyInの概念をしっかりキープしている (2026/11/05)
    // $決めちゃえばいいかなと、動き変だなと思ったらそのとき考えればいいかなと
    // $いやコメント読んでた (コメント見て思い出した)
    // OneDayのみ時代とTwoDayで複数日数対応した時代で、概念を細かく分けないといけなくなる話。
    /**
     * Returns whether this ticket has no permitted visits remaining.
     *
     * @return {@code true} if all permitted visits have been used.
     */
    public boolean isAlreadyIn() {
        return alreadyIn;
    }
}
