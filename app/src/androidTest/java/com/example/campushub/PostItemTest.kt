package com.example.campushub

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.campushub.model.CampusPost
import com.example.campushub.ui.feed.PostItem
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PostItemTest {
    @get:Rule
    val composeTestRule = createComposeRule()
    private val samplePost = CampusPost(
        id = "post_1",
        authorId = "user_123",
        authorEmail = "alex@campus.edu",
        content = "Welcome to CampusHub Hackathon!",
        timestamp = System.currentTimeMillis(),
        likes = listOf("user_123", "user_456")
    )
    @Test
    fun postItem_displaysAuthorContentAndLikeCount(){
        composeTestRule.setContent {
            PostItem(
                post = samplePost,
                isLiked = false,
                isAuthor = false,
                onLikeClick = {},
                onDeleteClick = {}
            )
        }
        composeTestRule.onNodeWithText("alex@campus.edu").assertIsDisplayed()
        composeTestRule.onNodeWithText("Welcome to CampusHub Hackathon!").assertIsDisplayed()
        composeTestRule.onNodeWithText("2").assertIsDisplayed()

    }
    @Test
    fun postItem_whenIsAuthor_showsDeleteButton(){
        composeTestRule.setContent {
            PostItem(
                post = samplePost,
                isLiked = false,
                isAuthor = true,
                onDeleteClick = {},
                onLikeClick = {}
            )
        }
        composeTestRule.onNodeWithContentDescription("Delete").assertIsDisplayed()
    }
    @Test
    fun postItem_whenNotAuthor_doesNotShowDeleteButton(){
        composeTestRule.setContent {
            PostItem(
                post = samplePost,
                isLiked = false,
                isAuthor = false,
                onDeleteClick = {},
                onLikeClick = {}
            )
        }
        composeTestRule.onNodeWithContentDescription("Delete").assertDoesNotExist()
    }
    @Test
    fun postItem_clickingLikeButton_invokesCallback(){
        var likeCliicked = false
        composeTestRule.setContent {
            PostItem(
                post = samplePost,
                isLiked = false,
                isAuthor = false,
                onLikeClick =
                    {likeCliicked=true},
                onDeleteClick = {}
            )
        }
        composeTestRule.onNodeWithContentDescription("Like").performClick()
        assertTrue(likeCliicked)
    }
}