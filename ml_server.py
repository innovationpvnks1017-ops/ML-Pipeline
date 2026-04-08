# ================= IMPORT =================
import matplotlib
matplotlib.use('Agg') 
from flask import Flask, request, jsonify, send_from_directory
from flask_cors import CORS
import pandas as pd
import numpy as np
import os, uuid, base64, io
import matplotlib.pyplot as plt
import seaborn as sns

from sklearn.model_selection import train_test_split
from sklearn.metrics import accuracy_score, confusion_matrix, mean_squared_error, r2_score
from sklearn.cluster import KMeans
from sklearn.decomposition import PCA

# Models
from sklearn.linear_model import LogisticRegression, LinearRegression
from sklearn.tree import DecisionTreeClassifier, DecisionTreeRegressor
from sklearn.ensemble import RandomForestClassifier, RandomForestRegressor, GradientBoostingClassifier, GradientBoostingRegressor
from sklearn.svm import SVC, SVR
from sklearn.naive_bayes import GaussianNB

# Datasets
from sklearn.datasets import load_iris, load_wine, load_diabetes, fetch_california_housing

# ================= SETUP =================
app = Flask(__name__)
CORS(app, resources={r"/*": {"origins": "*"}}) 

IMG_FOLDER = "images"
os.makedirs(IMG_FOLDER, exist_ok=True)

LOCAL_ADDR = "127.0.0.1"
PORT = 5000
BASE_URL = f"http://{LOCAL_ADDR}:{PORT}"

# ================= HELPERS =================
def save_plot():
    file_name = f"{uuid.uuid4()}.png"
    path = os.path.join(IMG_FOLDER, file_name)
    plt.savefig(path, bbox_inches='tight', dpi=85)
    plt.close('all')
    return f"{BASE_URL}/images/{file_name}"

def get_model(name):
    name = name.strip()
    if name == "Logistic Regression": return LogisticRegression(max_iter=1000)
    if name == "Random Forest Classifier": return RandomForestClassifier(n_estimators=50)
    if name == "Decision Tree Classifier": return DecisionTreeClassifier()
    if name == "SVM Classifier": return SVC(probability=True)
    if name == "Gradient Boosting Classifier": return GradientBoostingClassifier(n_estimators=50)
    if name == "Naive Bayes": return GaussianNB()
    if name == "Linear Regression": return LinearRegression()
    if name == "Random Forest Regressor": return RandomForestRegressor(n_estimators=50)
    if name == "Gradient Boosting Regressor": return GradientBoostingRegressor(n_estimators=50)
    if name == "Decision Tree Regressor": return DecisionTreeRegressor()
    if name == "SVR (SVM Regression)": return SVR()
    return RandomForestClassifier()

# ================= ROUTES =================

@app.route('/analyze-csv', methods=['POST'])
def analyze_csv():
    try:
        req_data = request.json.get("customDataset")
        df = pd.read_csv(io.BytesIO(base64.b64decode(req_data)))
        cols = []
        for col in df.columns:
            u_count = df[col].nunique()
            is_num = pd.api.types.is_numeric_dtype(df[col])
            task = "regression" if (is_num and u_count > 15) else "classification"
            cols.append({"name": col, "task": task})
        return jsonify({"columns": cols})
    except Exception as e:
        return jsonify({"error": str(e)}), 500

@app.route('/train', methods=['POST'])
def train():
    try:
        plt.close('all')
        req = request.json
        algo_name = req.get("algorithm", "")
        dataset_name = req.get("datasetName", "")
        custom_data = req.get("customDataset")
        target_col = req.get("targetColumn")
        requested_visuals = req.get("visualizations", [])

        results = {
            "accuracy": None, "rmse": None, "r2": None, "loss": None,
            "confusionMatrixUrl": None, "featureImportanceUrl": None,
            "correlationUrl": None, "distributionUrl": None,
            "regressionPlotUrl": None, "kmeansUrl": None, "pcaUrl": None
        }

        # 1. DATA LOADING
        if custom_data:
            df = pd.read_csv(io.BytesIO(base64.b64decode(custom_data)))
            for col in df.columns:
                if not pd.api.types.is_numeric_dtype(df[col]):
                    df[col] = pd.Categorical(df[col].astype(str)).codes
            df = df.dropna()
            y = df[target_col] if target_col in df.columns else df.iloc[:, -1]
            X = df.drop(columns=[target_col]) if target_col in df.columns else df.iloc[:, :-1]
        else:
            if "Iris" in dataset_name: raw = load_iris()
            elif "Wine" in dataset_name: raw = load_wine()
            elif "Diabetes" in dataset_name: raw = load_diabetes()
            else: raw = fetch_california_housing()
            X = pd.DataFrame(raw.data, columns=raw.feature_names)
            y = pd.Series(raw.target)
            df = X.copy(); df['target'] = y

        # 2. TASK LOGIC
        is_clf = any(word in algo_name for word in ["Classifier", "Logistic", "Naive", "SVM Classifier"])
        
        # 3. TRAINING
        X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42)
        model = get_model(algo_name)
        model.fit(X_train, y_train)
        preds = model.predict(X_test)

        # 4. METRICS
        if is_clf:
            results["accuracy"] = float(accuracy_score(y_test, preds))
            results["loss"] = float(1.0 - results["accuracy"])
        else:
            results["rmse"] = float(np.sqrt(mean_squared_error(y_test, preds)))
            results["r2"] = float(r2_score(y_test, preds))

        # 5. VISUALIZATIONS
        
        if "correlation" in requested_visuals:
            plt.figure(figsize=(10, 8))
            sns.heatmap(df.corr(), cmap='coolwarm', annot=False)
            results["correlationUrl"] = save_plot()

        if "distribution" in requested_visuals:
            plt.figure(figsize=(6, 4))
            sns.histplot(y, kde=True, color='purple')
            results["distributionUrl"] = save_plot()

        if is_clf and "confusion_matrix" in requested_visuals:
            plt.figure(figsize=(5, 4))
            sns.heatmap(confusion_matrix(y_test, preds), annot=True, fmt='d', cmap='Blues')
            results["confusionMatrixUrl"] = save_plot()

        if not is_clf and "regression_plot" in requested_visuals:
            plt.figure(figsize=(6, 4))
            plt.scatter(y_test, preds, alpha=0.5)
            plt.plot([y_test.min(), y_test.max()], [y_test.min(), y_test.max()], 'r--')
            results["regressionPlotUrl"] = save_plot()

        if "feature_importance" in requested_visuals:
            if hasattr(model, 'feature_importances_'):
                plt.figure(figsize=(8, 5))
                pd.Series(model.feature_importances_, index=X.columns).nlargest(10).plot(kind='barh')
                results["featureImportanceUrl"] = save_plot()
            elif hasattr(model, 'coef_'):
                plt.figure(figsize=(8, 5))
                # Handle multi-class coef_ by taking mean of absolute values
                importance = np.mean(np.abs(model.coef_), axis=0) if model.coef_.ndim > 1 else np.abs(model.coef_)
                pd.Series(importance, index=X.columns).nlargest(10).plot(kind='barh')
                results["featureImportanceUrl"] = save_plot()

        # Unsupervised Extras (Generated on the fly if selected)
        if "pca" in requested_visuals:
            pca_data = PCA(n_components=2).fit_transform(X)
            plt.figure(figsize=(6, 4))
            plt.scatter(pca_data[:, 0], pca_data[:, 1], c=y, cmap='viridis', alpha=0.6)
            plt.title("PCA Projection")
            results["pcaUrl"] = save_plot()

        if "kmeans" in requested_visuals:
            km = KMeans(n_clusters=3, n_init=10).fit(X)
            plt.figure(figsize=(6, 4))
            plt.scatter(X.iloc[:, 0], X.iloc[:, 1], c=km.labels_, cmap='tab10', alpha=0.6)
            plt.title("K-Means Clustering (First 2 Features)")
            results["kmeansUrl"] = save_plot()

        return jsonify(results)

    except Exception as e:
        plt.close('all')
        print(f"Server Error: {str(e)}")
        return jsonify({"error": str(e)}), 500

@app.route('/images/<filename>')
def get_image(filename):
    return send_from_directory(IMG_FOLDER, filename)

if __name__ == '__main__':
    app.run(host=LOCAL_ADDR, port=PORT, debug=True, threaded=True)