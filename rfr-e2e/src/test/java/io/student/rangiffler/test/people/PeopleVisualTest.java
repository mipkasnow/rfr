package io.student.rangiffler.test.people;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.ApiLogin;
import io.student.rangiffler.jupiter.annotation.Theme;
import io.student.rangiffler.jupiter.annotation.ThemeMode;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.ui.page.PeoplePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@UiTest
@DisplayName("People: скриншоты пустого состояния")
class PeopleVisualTest {
    abstract static class EmptyPeopleScreenshots {
        abstract String baseline();

        @Test
        @DisplayName("Пустой список друзей совпадает с эталоном")
        void emptyFriendsMatchesBaseline(Page page, @ApiLogin @User TestUser user) {
            new PeoplePage(page).open()
                    .table()
                    .checkThatEmptyScreenshot(baseline());
        }
    }

    @Nested
    @DisplayName("светлая тема")
    class Light extends EmptyPeopleScreenshots {
        @Override
        String baseline() {
            return "people-empty-light";
        }
    }

    @Nested
    @Theme(ThemeMode.DARK)
    @DisplayName("тёмная тема")
    class Dark extends EmptyPeopleScreenshots {
        @Override
        String baseline() {
            return "people-empty-dark";
        }
    }
}
