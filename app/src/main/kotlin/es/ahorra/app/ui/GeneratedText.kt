// GENERADO por tools/gen_v2_text.py. No editar a mano.
package es.ahorra.app.ui

import androidx.annotation.StringRes
import es.ahorra.app.R
import es.ahorra.core.AchievementCategory
import es.ahorra.core.AchievementRarity
import es.ahorra.core.GoalCategory
import es.ahorra.core.GoalPriority
import es.ahorra.core.RewardSlot
import es.ahorra.core.TrophyCategory
import es.ahorra.core.Metal

@StringRes
fun AchievementCategory.labelRes(): Int = when (this) {
    AchievementCategory.FIRST_STEPS -> R.string.achcat_first_steps
    AchievementCategory.CONSISTENCY -> R.string.achcat_consistency
    AchievementCategory.DISCIPLINE -> R.string.achcat_discipline
    AchievementCategory.BIG_GOALS -> R.string.achcat_big_goals
    AchievementCategory.SMALL_WINS -> R.string.achcat_small_wins
    AchievementCategory.EXPLORATION -> R.string.achcat_exploration
    AchievementCategory.COLLECTING -> R.string.achcat_collecting
    AchievementCategory.EVOLUTION -> R.string.achcat_evolution
    AchievementCategory.SPECIAL_CHALLENGES -> R.string.achcat_special_challenges
    AchievementCategory.PERSONAL_MILESTONES -> R.string.achcat_personal_milestones
    AchievementCategory.SECRET -> R.string.achcat_secret
}

@StringRes
fun AchievementRarity.labelRes(): Int = when (this) {
    AchievementRarity.COMMON -> R.string.achrar_common
    AchievementRarity.UNCOMMON -> R.string.achrar_uncommon
    AchievementRarity.RARE -> R.string.achrar_rare
    AchievementRarity.EPIC -> R.string.achrar_epic
    AchievementRarity.LEGENDARY -> R.string.achrar_legendary
}

@StringRes
fun RewardSlot.labelRes(): Int = when (this) {
    RewardSlot.THEME -> R.string.slot_theme
    RewardSlot.FRAME -> R.string.slot_frame
    RewardSlot.SCENE -> R.string.slot_scene
    RewardSlot.EFFECT -> R.string.slot_effect
    RewardSlot.ACCESSORY -> R.string.slot_accessory
}

@StringRes
fun TrophyCategory.labelRes(): Int = when (this) {
    TrophyCategory.FIRST_STEPS -> R.string.tcat_first_steps
    TrophyCategory.CONSISTENCY -> R.string.tcat_consistency
    TrophyCategory.DISCIPLINE -> R.string.tcat_discipline
    TrophyCategory.GOALS -> R.string.tcat_goals
    TrophyCategory.GROWTH -> R.string.tcat_growth
    TrophyCategory.PLANNING -> R.string.tcat_planning
    TrophyCategory.SPECIAL_COLLECTIONS -> R.string.tcat_special_collections
    TrophyCategory.MONTHLY_CHALLENGES -> R.string.tcat_monthly_challenges
}

@StringRes
fun Metal.labelRes(): Int = when (this) {
    Metal.GRAPHITE -> R.string.metal_graphite
    Metal.SILVER -> R.string.metal_silver
    Metal.GOLD -> R.string.metal_gold
    Metal.PLATINUM -> R.string.metal_platinum
}

@StringRes
fun GoalCategory.labelRes(): Int = when (this) {
    GoalCategory.TECH -> R.string.category_tech
    GoalCategory.TRAVEL -> R.string.category_travel
    GoalCategory.STUDIES -> R.string.category_studies
    GoalCategory.HOUSING -> R.string.category_housing
    GoalCategory.EMERGENCY -> R.string.category_emergency
    GoalCategory.TRANSPORT -> R.string.category_transport
    GoalCategory.HEALTH -> R.string.category_health
    GoalCategory.LEISURE -> R.string.category_leisure
    GoalCategory.FAMILY -> R.string.category_family
    GoalCategory.PERSONAL -> R.string.category_personal
    GoalCategory.OTHER -> R.string.category_other
}

@StringRes
fun GoalPriority.labelRes(): Int = when (this) {
    GoalPriority.LOW -> R.string.priority_low
    GoalPriority.NORMAL -> R.string.priority_normal
    GoalPriority.HIGH -> R.string.priority_high
}

/** Título de un logro del catálogo v2 (0 si el id no existe). */
@StringRes
fun achievementTitleRes(id: String): Int = when (id) {
    "first_goal" -> R.string.ach2_first_goal_title
    "first_contribution" -> R.string.ach2_first_contribution_title
    "name_your_pet" -> R.string.ach2_name_your_pet_title
    "say_your_name" -> R.string.ach2_say_your_name_title
    "streak_2" -> R.string.ach2_streak_2_title
    "streak_3" -> R.string.ach2_streak_3_title
    "streak_6" -> R.string.ach2_streak_6_title
    "streak_12" -> R.string.ach2_streak_12_title
    "streak_24" -> R.string.ach2_streak_24_title
    "contribs_10" -> R.string.ach2_contribs_10_title
    "contribs_50" -> R.string.ach2_contribs_50_title
    "contribs_100" -> R.string.ach2_contribs_100_title
    "days_30" -> R.string.ach2_days_30_title
    "goal_25" -> R.string.ach2_goal_25_title
    "goal_50" -> R.string.ach2_goal_50_title
    "goal_75" -> R.string.ach2_goal_75_title
    "goal_done" -> R.string.ach2_goal_done_title
    "goals_done_3" -> R.string.ach2_goals_done_3_title
    "goals_done_5" -> R.string.ach2_goals_done_5_title
    "extra_contribution" -> R.string.ach2_extra_contribution_title
    "note_added" -> R.string.ach2_note_added_title
    "early_bird" -> R.string.ach2_early_bird_title
    "three_in_a_month" -> R.string.ach2_three_in_a_month_title
    "two_goals" -> R.string.ach2_two_goals_title
    "own_icon" -> R.string.ach2_own_icon_title
    "describe_goal" -> R.string.ach2_describe_goal_title
    "three_categories" -> R.string.ach2_three_categories_title
    "add_friend" -> R.string.ach2_add_friend_title
    "custom_milestones" -> R.string.ach2_custom_milestones_title
    "collect_5" -> R.string.ach2_collect_5_title
    "collect_15" -> R.string.ach2_collect_15_title
    "collect_40" -> R.string.ach2_collect_40_title
    "collect_80" -> R.string.ach2_collect_80_title
    "collect_120" -> R.string.ach2_collect_120_title
    "first_scout" -> R.string.ach2_first_scout_title
    "first_guardian" -> R.string.ach2_first_guardian_title
    "family_complete" -> R.string.ach2_family_complete_title
    "guardians_3" -> R.string.ach2_guardians_3_title
    "families_complete_5" -> R.string.ach2_families_complete_5_title
    "challenge_accepted" -> R.string.ach2_challenge_accepted_title
    "challenge_done" -> R.string.ach2_challenge_done_title
    "challenges_done_3" -> R.string.ach2_challenges_done_3_title
    "challenges_done_10" -> R.string.ach2_challenges_done_10_title
    "level_3" -> R.string.ach2_level_3_title
    "level_5" -> R.string.ach2_level_5_title
    "level_8" -> R.string.ach2_level_8_title
    "rest_is_progress" -> R.string.ach2_rest_is_progress_title
    "year_together" -> R.string.ach2_year_together_title
    "leap_day" -> R.string.ach2_leap_day_title
    "new_year" -> R.string.ach2_new_year_title
    "comeback" -> R.string.ach2_comeback_title
    "tidy_up" -> R.string.ach2_tidy_up_title
    "first_milestone" -> R.string.ach2_first_milestone_title
    "discipline" -> R.string.ach2_discipline_title
    "achievement" -> R.string.ach2_achievement_title
    "growth" -> R.string.ach2_growth_title
    "consistency" -> R.string.ach2_consistency_title
    "prestige" -> R.string.ach2_prestige_title
    else -> 0
}

@StringRes
fun achievementDescRes(id: String): Int = when (id) {
    "first_goal" -> R.string.ach2_first_goal_desc
    "first_contribution" -> R.string.ach2_first_contribution_desc
    "name_your_pet" -> R.string.ach2_name_your_pet_desc
    "say_your_name" -> R.string.ach2_say_your_name_desc
    "streak_2" -> R.string.ach2_streak_2_desc
    "streak_3" -> R.string.ach2_streak_3_desc
    "streak_6" -> R.string.ach2_streak_6_desc
    "streak_12" -> R.string.ach2_streak_12_desc
    "streak_24" -> R.string.ach2_streak_24_desc
    "contribs_10" -> R.string.ach2_contribs_10_desc
    "contribs_50" -> R.string.ach2_contribs_50_desc
    "contribs_100" -> R.string.ach2_contribs_100_desc
    "days_30" -> R.string.ach2_days_30_desc
    "goal_25" -> R.string.ach2_goal_25_desc
    "goal_50" -> R.string.ach2_goal_50_desc
    "goal_75" -> R.string.ach2_goal_75_desc
    "goal_done" -> R.string.ach2_goal_done_desc
    "goals_done_3" -> R.string.ach2_goals_done_3_desc
    "goals_done_5" -> R.string.ach2_goals_done_5_desc
    "extra_contribution" -> R.string.ach2_extra_contribution_desc
    "note_added" -> R.string.ach2_note_added_desc
    "early_bird" -> R.string.ach2_early_bird_desc
    "three_in_a_month" -> R.string.ach2_three_in_a_month_desc
    "two_goals" -> R.string.ach2_two_goals_desc
    "own_icon" -> R.string.ach2_own_icon_desc
    "describe_goal" -> R.string.ach2_describe_goal_desc
    "three_categories" -> R.string.ach2_three_categories_desc
    "add_friend" -> R.string.ach2_add_friend_desc
    "custom_milestones" -> R.string.ach2_custom_milestones_desc
    "collect_5" -> R.string.ach2_collect_5_desc
    "collect_15" -> R.string.ach2_collect_15_desc
    "collect_40" -> R.string.ach2_collect_40_desc
    "collect_80" -> R.string.ach2_collect_80_desc
    "collect_120" -> R.string.ach2_collect_120_desc
    "first_scout" -> R.string.ach2_first_scout_desc
    "first_guardian" -> R.string.ach2_first_guardian_desc
    "family_complete" -> R.string.ach2_family_complete_desc
    "guardians_3" -> R.string.ach2_guardians_3_desc
    "families_complete_5" -> R.string.ach2_families_complete_5_desc
    "challenge_accepted" -> R.string.ach2_challenge_accepted_desc
    "challenge_done" -> R.string.ach2_challenge_done_desc
    "challenges_done_3" -> R.string.ach2_challenges_done_3_desc
    "challenges_done_10" -> R.string.ach2_challenges_done_10_desc
    "level_3" -> R.string.ach2_level_3_desc
    "level_5" -> R.string.ach2_level_5_desc
    "level_8" -> R.string.ach2_level_8_desc
    "rest_is_progress" -> R.string.ach2_rest_is_progress_desc
    "year_together" -> R.string.ach2_year_together_desc
    "leap_day" -> R.string.ach2_leap_day_desc
    "new_year" -> R.string.ach2_new_year_desc
    "comeback" -> R.string.ach2_comeback_desc
    "tidy_up" -> R.string.ach2_tidy_up_desc
    "first_milestone" -> R.string.ach2_first_milestone_desc
    "discipline" -> R.string.ach2_discipline_desc
    "achievement" -> R.string.ach2_achievement_desc
    "growth" -> R.string.ach2_growth_desc
    "consistency" -> R.string.ach2_consistency_desc
    "prestige" -> R.string.ach2_prestige_desc
    else -> 0
}

@androidx.annotation.DrawableRes
fun trophyDrawableRes(id: String): Int = when (id) {
    "first_goal" -> R.drawable.trophy_first_goal
    "first_contribution" -> R.drawable.trophy_first_contribution
    "name_your_pet" -> R.drawable.trophy_name_your_pet
    "say_your_name" -> R.drawable.trophy_say_your_name
    "streak_2" -> R.drawable.trophy_streak_2
    "streak_3" -> R.drawable.trophy_streak_3
    "streak_6" -> R.drawable.trophy_streak_6
    "streak_12" -> R.drawable.trophy_streak_12
    "streak_24" -> R.drawable.trophy_streak_24
    "contribs_10" -> R.drawable.trophy_contribs_10
    "contribs_50" -> R.drawable.trophy_contribs_50
    "contribs_100" -> R.drawable.trophy_contribs_100
    "days_30" -> R.drawable.trophy_days_30
    "goal_25" -> R.drawable.trophy_goal_25
    "goal_50" -> R.drawable.trophy_goal_50
    "goal_75" -> R.drawable.trophy_goal_75
    "goal_done" -> R.drawable.trophy_goal_done
    "goals_done_3" -> R.drawable.trophy_goals_done_3
    "goals_done_5" -> R.drawable.trophy_goals_done_5
    "extra_contribution" -> R.drawable.trophy_extra_contribution
    "note_added" -> R.drawable.trophy_note_added
    "early_bird" -> R.drawable.trophy_early_bird
    "three_in_a_month" -> R.drawable.trophy_three_in_a_month
    "two_goals" -> R.drawable.trophy_two_goals
    "own_icon" -> R.drawable.trophy_own_icon
    "describe_goal" -> R.drawable.trophy_describe_goal
    "three_categories" -> R.drawable.trophy_three_categories
    "add_friend" -> R.drawable.trophy_add_friend
    "custom_milestones" -> R.drawable.trophy_custom_milestones
    "collect_5" -> R.drawable.trophy_collect_5
    "collect_15" -> R.drawable.trophy_collect_15
    "collect_40" -> R.drawable.trophy_collect_40
    "collect_80" -> R.drawable.trophy_collect_80
    "collect_120" -> R.drawable.trophy_collect_120
    "first_scout" -> R.drawable.trophy_first_scout
    "first_guardian" -> R.drawable.trophy_first_guardian
    "family_complete" -> R.drawable.trophy_family_complete
    "guardians_3" -> R.drawable.trophy_guardians_3
    "families_complete_5" -> R.drawable.trophy_families_complete_5
    "challenge_accepted" -> R.drawable.trophy_challenge_accepted
    "challenge_done" -> R.drawable.trophy_challenge_done
    "challenges_done_3" -> R.drawable.trophy_challenges_done_3
    "challenges_done_10" -> R.drawable.trophy_challenges_done_10
    "level_3" -> R.drawable.trophy_level_3
    "level_5" -> R.drawable.trophy_level_5
    "level_8" -> R.drawable.trophy_level_8
    "rest_is_progress" -> R.drawable.trophy_rest_is_progress
    "year_together" -> R.drawable.trophy_year_together
    "leap_day" -> R.drawable.trophy_leap_day
    "new_year" -> R.drawable.trophy_new_year
    "comeback" -> R.drawable.trophy_comeback
    "tidy_up" -> R.drawable.trophy_tidy_up
    "first_milestone" -> R.drawable.trophy_first_milestone
    "discipline" -> R.drawable.trophy_discipline
    "achievement" -> R.drawable.trophy_achievement
    "growth" -> R.drawable.trophy_growth
    "consistency" -> R.drawable.trophy_consistency
    "prestige" -> R.drawable.trophy_prestige
    else -> 0
}

@StringRes
fun rewardNameRes(id: String): Int = when (id) {
    "theme_aurora" -> R.string.reward_theme_aurora
    "theme_graphite" -> R.string.reward_theme_graphite
    "theme_dusk" -> R.string.reward_theme_dusk
    "frame_thin" -> R.string.reward_frame_thin
    "frame_double" -> R.string.reward_frame_double
    "frame_emerald" -> R.string.reward_frame_emerald
    "frame_halo" -> R.string.reward_frame_halo
    "scene_meadow" -> R.string.reward_scene_meadow
    "scene_night" -> R.string.reward_scene_night
    "scene_dunes" -> R.string.reward_scene_dunes
    "scene_reef" -> R.string.reward_scene_reef
    "scene_peak" -> R.string.reward_scene_peak
    "scene_aurora" -> R.string.reward_scene_aurora
    "fx_soft_confetti" -> R.string.reward_fx_soft_confetti
    "fx_sparkle" -> R.string.reward_fx_sparkle
    "fx_glow" -> R.string.reward_fx_glow
    "acc_scarf" -> R.string.reward_acc_scarf
    "acc_glasses" -> R.string.reward_acc_glasses
    "acc_hat" -> R.string.reward_acc_hat
    "acc_cape" -> R.string.reward_acc_cape
    "acc_crown" -> R.string.reward_acc_crown
    else -> 0
}
