module.exports = {
  default: {
    paths: ["src/test/features/**/*.feature"],
    requireModule: ["tsx/cjs"],               // load .ts files directly
    require: [
      "src/test/support/common/**/*.ts",      // World + shared hooks: must load FIRST
      "src/test/support/**/*.ts",             // module hooks and data helpers
      "src/test/step_definitions/**/*.ts",
    ],
    format: [
      "progress-bar",
      "html:reports/cucumber-report.html",
      "json:reports/cucumber-report.json",
    ],
    formatOptions: { snippetInterface: "async-await" },
  },
};
