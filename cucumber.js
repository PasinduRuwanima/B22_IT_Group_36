// Load the shared World and hooks exactly once, before module hooks.
module.exports = {
  default: {
    paths: ["src/test/features/**/*.feature"],
    requireModule: ["tsx/cjs"],
    require: [
      "src/test/support/common/world.ts",
      "src/test/support/common/hooks.ts",
      "src/test/support/*/hooks.ts",
      "src/test/step_definitions/**/*.ts"
    ],
    parallel: 0,
    format: [
      "progress-bar",
      "html:reports/cucumber-report.html",
      "json:reports/cucumber-report.json",
      "junit:reports/cucumber-junit.xml"
    ],
    formatOptions: { snippetInterface: "async-await" }
  }
};
