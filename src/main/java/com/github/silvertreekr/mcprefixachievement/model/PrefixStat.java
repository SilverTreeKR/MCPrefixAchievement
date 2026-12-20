package com.github.silvertreekr.mcprefixachievement.model;

public enum PrefixStat {
    NONE,
    // 접속 관련
    JOIN,

    // 블럭 파괴 관련
    BREAK_BLOCK,
    BREAK_DIAMOND_ORE,
    BREAK_ANY_CROP,

    // 블럭 설치 관련
    PLACE_BLOCK,
    PLACE_REDSTONE_TORCH,
    PLACE_TNT,

    // 플레이어 죽음 관련
    ANY_DEATH_COUNT,
    LAVA_DEATH_COUNT,
    VOID_DEATH_COUNT,

    // 아이템 획득 관련
    GET_DRAGON_BREATH,
    GET_DRAGON_EGG,
    GET_COCOA_BEANS,

    // 엔티티 죽음 관련
    KILL_ENDERMAN_BY_MACE,
    KILL_ENDER_DRAGON,
    KILL_WANDERING_TRADER,
    KILL_WARDEN,

    // 낚시 관련
    CAUGHT_ANY_FISH,

    // 늑대 길들이기 관련
    TAME_ALL_WOLVES,
    TAME_ASHEN_WOLF,
    TAME_BLACK_WOLF,
    TAME_CHESTNUT_WOLF,
    TAME_PALE_WOLF,
    TAME_RUSTY_WOLF,
    TAME_SNOWY_WOLF,
    TAME_SPOTTED_WOLF,
    TAME_STRIPED_WOLF,
    TAME_WOODS_WOLF,
    ;
}
