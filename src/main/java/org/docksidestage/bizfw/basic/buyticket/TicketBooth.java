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
import java.util.EnumMap;

// done kojima javadoc, author追加お願いします by jflute (2026/11/24)
// (他も見直してみてください)
/**
 *  A booth that sells park passports. It issues tickets and manages inventory. <br>
 *  (パーク用パスポートを販売する窓口です。チケットの発行と在庫数の管理を行います。)<br>
 *
 * @author yugo-kojima-biz
 */
public class TicketBooth {

    // ===================================================================================
    //                                                                          Definition
    //                                                                          ==========
    private static final int MAX_QUANTITY = 10;
// 以前の実装のおもいで:
//    private static final int ONE_DAY_PRICE = 7400; // when 2019/06/15
//    private static final int TWO_DAY_PRICE = 13200;
//    private static final int FOUR_DAY_PRICE = 22400;
//    private static final int NIGHT_ONLY_TWO_DAY_PRICE = 7400;
    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    private Integer salesProceeds; // null allowed: until first purchase
    private final TicketPrices ticketPrices = new TicketPrices();

    // TODO kojima 変数名、複数の在庫を表現しているもの感が欲しい by jflute (2026/12/23)
    // e.g. quantitiesByType, quantityByTypeMap, quantityMap
    private final EnumMap<TicketType,Integer> quantityByType = new EnumMap<>(TicketType.class); // TicketTypeを"key"に空の在庫表？を作成する **"TicketType.class"** → クラスリテラル！！！

    // TODO kojima clockさんがunusedになっている by jflute (2026/12/23)
    private final Clock clock;

// 以前の実装のおもいで:
//    private int quantity = MAX_QUANTITY;
//    private Integer change;

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    public TicketBooth() {
        this(Clock.systemDefaultZone());
    }

    public TicketBooth(Clock clock) {
        if (clock == null) // 引数をnullNにするとオーバーロードするコンストラクタはこっちを選ぶ？？
            throw new NullPointerException("clock");
        this.clock = clock;
        for (TicketType type : TicketType.values()) {
            quantityByType.put(type,MAX_QUANTITY);
        }
    }



    //    // back up
    //    // 在庫の量を一個減らしてhandedMoneyを売上？として計上する →お金足りなくても在庫あげちゃう？
    //    public void buyOneDayPassport(Integer handedMoney) {
    //        if (quantity <= 0) {
    //            throw new TicketSoldOutException("Sold out");
    //        }
    //        --quantity;
    //        if (handedMoney < ONE_DAY_PRICE) {
    //            throw new TicketShortMoneyException("Short money: " + handedMoney);
    //        }
    //        if (salesProceeds != null) { // second or more purchase
    //            salesProceeds = salesProceeds + handedMoney; // 釣り銭見てる？
    //        } else { // first purchase
    //            salesProceeds = handedMoney;
    //        }
    //    }

    // ===================================================================================
    //                                                                          Buy Ticket
    //                                                                          ==========
    // you can rewrite comments for your own language by jflute
    // e.g. Japanese
    // /**
    // * 1Dayパスポートを買う、パークゲスト用のメソッド。
    // * @param handedMoney パークゲストから手渡しされたお金(金額) (NotNull, NotMinus)
    // * @throws TicketSoldOutException ブース内のチケットが売り切れだったら
    // * @throws TicketShortMoneyException 買うのに金額が足りなかったら
    // */
    // 在庫の量を一個減らしてhandedMoneyを売上？として計上する →お金足りなくても在庫あげちゃう？
    // ① test_class_letsFix_ticketQuantityReduction()
//    public void buyOneDayPassport(Integer handedMoney) {
//        if (quantity <= 0) {
//            throw new TicketSoldOutException("Sold out");
//        }
////        --quantity; // ①の修正
//        if (handedMoney < ONE_DAY_PRICE) {
//            throw new TicketShortMoneyException("Short money: " + handedMoney);
//        }
//        if (salesProceeds != null) { // second or more purchase
//            salesProceeds = salesProceeds + handedMoney; // 釣り銭見てる？
//            --quantity; // ①の修正
//        } else { // first purchase
//            salesProceeds = handedMoney;
//            --quantity; // ①の修正
//        }
//    }

    // ②test_class_letsFix_salesProceedsIncrease()
//    public void buyOneDayPassport(Integer handedMoney) {
//        if (quantity <= 0) {
//            throw new TicketSoldOutException("Sold out");
//        }
//        //        --quantity; // ①の修正
//        if (handedMoney < ONE_DAY_PRICE) {
//            throw new TicketShortMoneyException("Short money: " + handedMoney);
//        }
//        change = handedMoney - ONE_DAY_PRICE;
//        if (salesProceeds != null) { // second or more purchase
//            salesProceeds = salesProceeds + ONE_DAY_PRICE; // 釣り銭見てる？
//            --quantity; // ①の修正
//        } else { // first purchase
//            salesProceeds = ONE_DAY_PRICE;
//            --quantity; // ①の修正
//        }
//    }
//
//    public int buyTwoDayPassport(Integer handedMoney) {
//        if (quantity <= 0) {
//            throw new TicketSoldOutException("Sold out");
//        }
//        //        --quantity; // ①の修正
//        if (handedMoney < TWO_DAY_PRICE) {
//            throw new TicketShortMoneyException("Short money: " + handedMoney);
//        }
//        change = handedMoney - TWO_DAY_PRICE;
//        if (salesProceeds != null) { // second or more purchase
//            salesProceeds = salesProceeds + TWO_DAY_PRICE; // 釣り銭見てる？
//            --quantity; // ①の修正
//        } else { // first purchase
//            salesProceeds = TWO_DAY_PRICE;
//            --quantity; // ①の修正
//        }
//        return  change;
//    }


    // ③ test_class_letsFix_refactor_recycle()
//    public void buyOneDayPassport(Integer handedMoney) {
//        buyPassport(handedMoney,ONE_DAY_PRICE);
//    }

//    public int buyTwoDayPassport(Integer handedMoney) {
//        int change = buyPassport(handedMoney,TWO_DAY_PRICE);
//        return change;
//    }
//
//    public int buyPassport(Integer handedMoney, Integer PRICE){
//        if (quantity <= 0) {
//            throw new TicketSoldOutException("Sold out");
//        }
//        //        --quantity; // ①の修正
//        if (handedMoney < PRICE) {
//            throw new TicketShortMoneyException("Short money: " + handedMoney);
//        }
//        change = handedMoney - PRICE;
//        if (salesProceeds != null) { // second or more purchase
//            salesProceeds = salesProceeds + PRICE; // 釣り銭見てる？
//            --quantity; // ①の修正
//        } else { // first purchase
//            salesProceeds = PRICE;
//            --quantity; // ①の修正
//        }
//        return  change;
//    }

//    // *******:ここから**********
//
//    // done kojima 戻り値の不統一をどうにかしていきましょう by jflute (2026/10/19)
//    // #1on1: $戻り値の不統一、思いながら60分過ぎた (2026/10/19)
//    // "要件が曖昧なところがあれば、適切だと思われる仕様を決めても良いです"
//    // とあるので、統一しちゃって多いです。
//
//    // ④ test_class_moreFix_return_ticket()
//    public Ticket buyOneDayPassport(Integer handedMoney) {
//        buyPassport(handedMoney,ONE_DAY_PRICE);
//        return new Ticket(ONE_DAY_PRICE, 1);
//    }
//
//    public TicketBuyResult buyTwoDayPassport(Integer handedMoney) {
//        TicketBuyResult result = new TicketBuyResult();
//        int change = buyPassport(handedMoney,TWO_DAY_PRICE);
//        result.price = TWO_DAY_PRICE;
//        result.change = change;
//
//        return result;
//    }
//
//    // test_class_moreFix_usePluralDays()用
////    public Ticket buyTwoDayPassport(Integer handedMoney) {
////        buyPassport(handedMoney,TWO_DAY_PRICE);
////        return new Ticket(TWO_DAY_PRICE,2);
////    }
//
//    public Ticket buyFourDayPassport(Integer handedMoney) {
//        buyPassport(handedMoney,FOUR_DAY_PRICE);
//        return new Ticket(FOUR_DAY_PRICE,4);
//    }
//
//    public Ticket buyNightOnlyTwoDayPassport(Integer handedMoney) {
//        buyPassport(handedMoney,buyNightOnlyTwoDay_PRICE);
//        return new Ticket(buyNightOnlyTwoDay_PRICE,2,true);
//    }
//
//    // done kojima 引数変数の名前は、基本小文字キャメルケース by jflute (2026/10/19)
//    // $何かの補完に引きづられたかも
//    // $JavaとかKotlinとかのキャメルケースのムードにまだ慣れてない
//    // キャメルケース: seaLand               // 通じる
//    // スネークケース: sea_land or SEA_LAND  // 通じにくい (アンスコつなぎ)
//    // ケバブケース: sea-land or SEA-LAND    // ほぼ通じない (ハイフンつなぎ)
//    //
//    // プログラムでは、キャメルケースが使われることが多い。
//    // ただ、スネークケースも局所的に使われたり、言語によってはメインで使われたり。
//    // DBのカラム名とかもスネークケースが多い。
//    //
//    // done kojima 内部処理なので、publicじゃなくてOK, privateで by jflute (2026/10/19)
//    // $油断した...
//    // #1on1: publicのbuyとprivateのbuyの先頭文字を変えて区別するテクニック (2026/10/19)
//    // メソッド一覧で紛れるってのと、会話上「buyメソッド」と読んだ時に紛れるので...
//    // e.g. doBuyPassport(実処理をしてる感), internalBuyPassport
//    // done kojima ↑にならって、メソッド名を変えてみてください by jflute (2026/10/19)
//    // 先に名前で区別を意識したら、public/private間違えなくなるかも
//    public int buyPassport(Integer handedMoney, Integer PRICE){
//        if (quantity <= 0) {
//            throw new TicketSoldOutException("Sold out");
//        }
//        //--quantity; // ①の修正
//        if (handedMoney < PRICE) {
//            throw new TicketShortMoneyException("Short money: " + handedMoney);
//        }
//        change = handedMoney - PRICE;
//
//        // #1on1: 在庫を減らすのは、売上計上と同時が業務的には良いとの話Good (2026/10/19)
//        // done kojima --quantityは、分岐してもどっちも同じなので...ifの外(後ろ)に by jflute (2026/10/19)
//        // (tips: 空行を空けて、salesProceedsとquantityがセットの処理だよ感を出す)
//        if (salesProceeds != null) { // second or more purchase
//            salesProceeds = salesProceeds + PRICE; // 釣り銭見てる？
//            --quantity; // ①の修正
//        } else { // first purchase
//            salesProceeds = PRICE;
//            --quantity; // ①の修正
//        }
//
//        return  change;
//    }
//
//    // *******:ここまで書き直します↓**********

    // done kojima JavaDoc, 戻り値を追加したので、@returnを追加してみましょう by jflute (2026/11/24)
    /**
     * Buy one-day passport, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @return The purchase result containing the issued ticket and change.
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     */
    public TicketBuyResult buyOneDayPassport(int handedMoney) {
        // done kojima 修行++: OneDay関連のデータの登場回数をもうちょい減らしたい by jflute (2026/12/09)
        // 今: ONE_DAY_PRICE, 1, false(nightOnly), TicketType.ONE_DAY の4つ
        // これを1個か2個くらいにしたいところ。(やろうと思えば1個できる)
        // 要はコピーして新しいチケット種別を作るときに修正箇所を減らしたい。
        // (「PRICEの追加」と「TicketTypeの追加」と関連修正箇所も二つあるけど一つにしたい)
        // #1on1: しっかり抽象化されているのでとてもGood (2026/12/23)
        // TicketTypeという概念にデータを持たせたことでまとまったデータになった。
        // チケット種別という概念を見出したというところが重要。
        return doBuyPassport(handedMoney, TicketType.ONE_DAY); // doの文脈...内部処理だからという記憶...
    }
//    /** Almost same as the previous method. (前のメソッドの構成と同じ) */
//    みたいにしようかと思いましたが...
//    コード上は見づらい
//    javadocはみやすい
// #1on1: javatryのエクササイズのjavadocがあんまり良くない (2026/12/09)
// 目線がたらい回しにされちゃうので、実際のコードではそれぞれで独立して書いたほうが良い。
    /**
     * Buy two-day passport, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @return The purchase result containing the issued ticket nad change.
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     */
    public TicketBuyResult buyTwoDayPassport(int handedMoney) {
        return doBuyPassport(handedMoney, TicketType.TWO_DAY); // doの文脈...内部処理だからという記憶...
    }
    /**
     * Buy four-day passport, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @return The purchase result containing the issued ticket nad change.
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     */
    public TicketBuyResult buyFourDayPassport(int handedMoney) {
        return doBuyPassport(handedMoney, TicketType.FOUR_DAY); // doの文脈...内部処理だからという記憶...
    }
    // done kojima javadoc, four-dayになっちゃってる by jflute (2026/12/09)
    /**
     * Buy two-day passport that can only be used at night, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @return The purchase result containing the issued ticket nad change.
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     */
    public TicketBuyResult buyNightOnlyTwoDayPassport(int handedMoney) {
        return doBuyPassport(handedMoney,TicketType.NIGHT_ONLY_TWO_DAY); // doの文脈...内部処理だからという記憶...
    }
    // done kojima javadoc, ここもちょっと変、引数も合ってない by jflute (2026/12/09)
    /**
     * Buy two-day passport that can only be used at night, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @param type the type of ticket to issue.
     * @return The purchase result containing the issued ticket nad change.
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     */
    private TicketBuyResult doBuyPassport(int handedMoney, TicketType type){ //内部処理→private!!!!!
        // done kojima インデントが変なので直しましょう by jflute (2026/11/05)
        // $なんで気づかなかったんだろう、AIに任せてるから意識が薄れてるかも
        // 自動フォーマッターが導入されていれば同じく意識は薄れたりするかも
        // 書いてる時のコード意識と、読んでる時のコード意識ってちょっと違うもの。
        // 出来上がった直後に、数秒でも読んでる時のコード意識になって見直す。
        // gitの差分をパッと見るのも手。(jfluteの場合はすぐできるようにショートカット設定してる)
        int price = ticketPrices.getPrice(type);
        if (quantityByType.get(type) <= 0) {
            throw new TicketSoldOutException("Sold out");
        }
        if (handedMoney < price) {
            throw new TicketShortMoneyException("Short money: " + handedMoney);
        }
        // done kojima 変数のスコープはできるだけ短く by jflute (2026/11/05)
        // changeがupdatedSalesProceedsの計算で使えちゃったりするので間違いやすい。
        // また、updatedSalesProceedsで使ってるのかな？って少し思ってしまう。
        // キリがない話で０にすることはできないんだけど、
        // TicketとかTicketBuyResultがスコープ長いほうがマシ。
        // 間違って指定したときでもたいていコンパイルエラーになる。
        // intとかStringとかがスコープ長いと間違いやすい。
        //
        // さらにアドバンス: メソッド小分けしてさらにスコープノイズを減らすやり方。
        // メソッド名で業務処理を表現して、引数で必要な値を表現する。
        // メソッド小分けで変数のスコープをコントロールする。
        //
        // #1on1: updatedSalesProceedsはあってもいいけど、なくてもいい (2026/11/24)
        // というか変数を作らなくて良いなら作らないほうが良い。(もちろん見栄えのために作ってもいいんだけど)
        //int updatedSalesProceeds;
        //if (salesProceeds == null) {
        //    updatedSalesProceeds = price;
        //} else {
        //    updatedSalesProceeds = salesProceeds + price;
        //}
        //salesProceeds = updatedSalesProceeds;
        // ↓↓↓
        if (salesProceeds == null) {
            salesProceeds = price;
        } else {
            salesProceeds = salesProceeds + price;
        }
        // #1on1: $三項演算子を使って実装できるのか？ (2026/11/24)
        // e.g.
        // A. salesProceeds = salesProceeds == null ? price : salesProceeds + price;
        // B. salesProceeds = (salesProceeds == null ? 0 : salesProceeds) + price;
        // $三項演算子をよむのちょっとドキドキする
        // $5月の研修で初めて三項演算子を知った
        // あくまで個人の自由の許容範囲内ではあるけれども...
        // jfluteの感覚だと、このケースだとどちらかというと、三項演算子の方が少し込み入ってるので避けるかも。
        // まあ要は、三項演算子で書けるからといって必ず書くわけじゃない。見やすさを配慮して使ったり使わなかったり。
        // $足し算が入ってるから...
        // そうそうそうそうそうそうそう曹操。素晴らしい。そのとおり計算が入っているので込み入りやすい。
        // ただ選ぶだけの分岐なら三項演算子でもシンプルになるが計算が入ってるとちょっとややしくなりやすい。
        // なので以下みたいに分離して、足す値だけを導出するのに三項演算子を使うというのもありかも。
        //
        // B':
        // int addedProceeds = (salesProceeds == null ? 0 : salesProceeds);
        // salesProceeds = addedProceeds + price;
        //
        // でもまあ、そんなに積極的に三項演算子は使わなくても良いと思う。(みもふたもない)

        // #1on1: チケット発行して在庫を減らす、と考えたらこの二つが近しい仲 (2026/11/24)
        // $心が二つある(^^
        // $質問: createBuyResult()の中で --quantity できるか？
        // 文法的に可能。チケットの発行と在庫を減らしをもっと近しくするならそういう考え方もあり
        TicketBuyResult result = createBuyResult(handedMoney, price, type);
        // #1on1: createBuyResult() のチケット発行と同時にやることにした (2026/11/24)
        //--quantity;

        return result;
    }

    /**
     * Buy passport of type specified.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @param price The price of ticket to purchase.
     * @param type the type of ticket to issue.
     * @return The purchase result containing the issued ticket nad change.
     */
    private TicketBuyResult createBuyResult(int handedMoney, int price, TicketType type) {
        int change = calculateChange(handedMoney, price);
        Ticket ticket = issueTicket(price, type);
        return new TicketBuyResult(ticket, change);
    }

    /**
     * Buy passport of type specified.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @param price The price of ticket to purchase.
     * @return The reminder of subtraction of handedMoney from price.
     */
    private int calculateChange(int handedMoney, int price) {
        return handedMoney - price;
    }

    /**
     * Specify passport to issue.
     * @param price The price of ticket to purchase.
     * @param type the type of ticket to issue.
     * @return The specified ticket to issue.
     */
//    private Ticket issueTicket(int price, int availableCount, boolean nightOnly, TicketType type) {
    private Ticket issueTicket(int price, TicketType type) {
        // #1on1: チケットの発行と在庫を減らしをもっと近しくする考え方をベースに一緒に実装 (2026/11/24)
        Ticket ticket = new Ticket(price, type);
//        --quantity;
        quantityByType.put(type,quantityByType.get(type)-1);
        return ticket;
    }

// done kojima まだインデントが変なところあり by jflute (2026/11/24)
//ここから↓

    /**
     * An exception thrown when the guest's payment is less than the ticket price. <br>
     * (支払額がチケットの価格に満たない場合に送出される例外。)
     */
    public static class TicketSoldOutException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public TicketSoldOutException(String msg) {
            super(msg);
        }
    }
    /**
     * An exception thrown when no tickets are left for sale. <br>
     * (販売できるチケットが残っていない場合に送出される例外。)
     */
    public static class TicketShortMoneyException extends RuntimeException {
// ここまで↑
        private static final long serialVersionUID = 1L;

        public TicketShortMoneyException(String msg) {
            super(msg);
        }
    }

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    // #1on1: いいね、個別のquantityとallも取れるようになっている (2026/12/23)
    // 呼び出し側がallのニュアンスで取るところもあるかもしれないので。
    // あっでも、Mapごと渡しているのか。。。
    // Mapごと渡すと汎用性が高いので、それはそれで呼び出し側も便利かもしれない。
    // ただ、mutable な map なので、TicketBooth以外の人が、mapを更新できてしまう。
    // なので、せめて読み取り専用のクラスとして渡したいところ。
    // e.g. return Collections.unmodifiableMap(quantityByType);

    // TODO kojima javadoc, @param が抜けている by jflute (2026/12/23)
    /**
     * Returns the number of tickets currently available for sale.
     * @return the remaining ticket quantity.
     */
    public int getQuantity(TicketType type) {
        return quantityByType.get(type);
    }
    /**
     * Returns the current stock quantities for all ticket types as a map.
     * @return a mutable map from ticket type to remaining stock quantity
     */
    public EnumMap<TicketType, Integer> getAllQuantity() {
        return quantityByType;
    }
    
    // TODO kojima javadoc, @returnをお願いします by jflute (2026/12/23)
    // (というか、既存の文章を @return に置き換えるだけでも良い)
    /**
     * Returns the cumulative sales proceeds from ticket purchase.
     * The value is {@code null} until the first purchase.
    */
    public Integer getSalesProceeds() {
        return salesProceeds;
    }
}
