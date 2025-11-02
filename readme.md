# AI Selenium Test Code Generator

This project automates the generation of Java Selenium test code from natural language requirements using NLP techniques.

## Features

- Converts plain English requirements into structured Selenium test cases.
- Dynamically generates Java page and test classes.
- Supports Maven-based Java projects.
- Utilizes NLP for extracting test steps.

## OCR Support

This project uses Tesseract OCR to extract and validate text from images during Selenium test automation.  
Ensure Tesseract is installed and available in your system path for OCR-related features to work.## Technologies Used

## Technologies Used
- Java
- Maven
- Python (for NLP processing)
- Selenium WebDriver
- Tesseract OCR (for extracting text from images in automated tests)
- Custom code generation utilities- Custom code generation utilities

## Project Structure

- `src/main/java/` — Java source code for code generation and utilities.
- `generator/` — Contains `TestCodeGenerator` and related classes.
- `nlp/` — NLP processing for extracting test cases from requirements.
- `utilities/` — Helper utilities for file and name handling.
- `run_model.py` — Python script for running local LLMs (e.g., GPT4All) for advanced NLP.

## Usage

1. **Write your requirement** in the `requirement` variable in `CodeGenRunner.java`.
2. **Run the main class**:
   - right-click `CodeGenRunner.java` and select "Run".
   - Or use Maven:
     `mvn exec:java -Dexec.mainClass="CodeGenRunner"`
3. **Generated files** will appear in the appropriate package folders under `src/main/java/`.

## Example Requirement
- Signup Page Validation
- Verify the imagetitle is automation exercise