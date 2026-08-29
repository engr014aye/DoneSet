import os
from PIL import Image

# Directories containing the images
drawable_dir = r"F:\Antigravity\Qadir Apps\DoneSet\app\src\main\res\drawable"

files_to_fix = [
    "play_store_icon.png",
    "feature_graphic.png",
    "app_icon.png"
]

print("Starting image conversion to true PNG format...")

for file_name in files_to_fix:
    file_path = os.path.join(drawable_dir, file_name)
    if os.path.exists(file_path):
        try:
            # Open the image using PIL (which detects the real format automatically)
            img = Image.open(file_path)
            # Re-save it strictly forcing PNG format
            img.save(file_path, "PNG")
            print(f"Successfully converted {file_name} to true PNG.")
        except Exception as e:
            print(f"Error converting {file_name}: {e}")
    else:
        print(f"File {file_name} not found in {drawable_dir}.")

print("Finished image conversion.")
