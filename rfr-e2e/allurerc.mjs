import { fileURLToPath } from "node:url";

const githubIssue = {
  nameTemplate: "#%s",
  urlTemplate: "https://github.com/mipkasnow/rfr/issues/%s",
};

export default {
  output: fileURLToPath(new URL("build/reports/allure-report/allureReport", import.meta.url)),
  plugins: {
    awesome: {
      options: {
        singleFile: false,
      },
    },
    failures: {
      import: fileURLToPath(new URL("failures-plugin.mjs", import.meta.url)),
      options: {
        results: fileURLToPath(new URL("build/allure-results", import.meta.url)),
        links: {
          github: githubIssue,
        },
      },
    },
  },
  categories: [
    {
      name: "visual",
      matchers: {
        statuses: ["failed"],
        trace: /io\.student\.rangiffler\.visual\.ScreenshotMismatchError/,
      },
    },
    {
      name: "stand",
      matchers: {
        statuses: ["failed", "broken"],
        trace: /net::ERR_|ECONNREFUSED|Connection refused|CommunicationsException|CannotGetJdbcConnectionException/,
      },
    },
    {
      name: "data",
      matchers: {
        statuses: ["broken"],
        trace: /BadSqlGrammarException|SQLSyntaxErrorException|DataIntegrityViolationException/,
      },
    },
  ],
  resolutions: {
    knownIssuesPath: fileURLToPath(new URL("build/known-issues.json", import.meta.url)),
    links: {
      github: githubIssue,
    },
    rules: [
      {
        resolution: "issue",
        issue: {
          id: "14",
          type: "github",
        },
        comment: "Mutation.deletePhoto — мок: отвечает true и не удаляет фото",
        testCaseId: [
          "[engine:junit-jupiter]/[class:io.student.rangiffler.test.travels.PhotoDeletionTest]/[method:deletedPhotoDisappearsAfterReload(com.microsoft.playwright.Page, io.student.rangiffler.data.TestUser)]",
        ],
        messageRegexp: "Expected: 3\\nReceived: 4",
      },
    ],
  },
};
