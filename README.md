phần của Ngân:

Java (app/src/main/java/com/example/englishmate/):
data/entity/Word.java
data/dao/WordDao.java
util/TtsHelper.java
ui/vocab/: WordAdapter, WordViewModel, VocabFragment, WordDetailActivity, AddEditWordActivity, FavoriteFragment, MyWordsActivity

Resource (app/src![img.png](img.png)/main/res/):

layout/: fragment_vocab.xml, item_word.xml, activity_word_detail.xml, activity_add_edit_word.xml, fragment_favorite.xml, activity_my_words.xml
menu/menu_word_detail.xml
drawable/: ic_volume, ic_star, ic_star_border, ic_check_circle, ic_add, ic_edit, ic_delete, ic_arrow_back (chỉ khi repo chưa có)
Không đẩy, mà gửi riêng cho Yến Ngọc

thêm vào file chung, nhắn Yến Ngọc tự thêm vào bản của cô ấy:

EnglishRepository: hàm isDuplicate(...)
SeedData.words(): 16 từ mới thêm
Constants: WORD_TOPICS, WORD_POS, EXTRA_WORD_ID, withAll
AndroidManifest.xml: 3 Activity (WordDetailActivity, AddEditWordActivity, MyWordsActivity)
Không đẩy (file tạm của bạn)

AppDatabase, UiU![img_1.png](img_1.png)tils, build.gradle.kts (bạn đã hạ AGP), libs.versions.toml, local.properties, .idea, .gradle.
